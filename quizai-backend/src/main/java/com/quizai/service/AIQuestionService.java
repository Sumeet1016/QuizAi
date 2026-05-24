package com.quizai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizai.dto.request.AIGenerateRequest;
import com.quizai.dto.response.AIGenerateResponse;
import com.quizai.dto.response.GenerateQuizResult;
import com.quizai.dto.response.QuestionResponse;
import com.quizai.dto.response.QuizInfo;
import com.quizai.entity.*;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuizType;
import com.quizai.exception.BadRequestException;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIQuestionService {

    private final QuestionRepository questionRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;
    private final QuizRepository quizRepository;

    @Value("${groq.api.key}")
    private String groqKey;

    @Value("${groq.api.url}")
    private String groqUrl;

    @Value("${groq.api.model}")
    private String groqModel;

    // 🔥 STRONG SYSTEM PROMPT
    private static final String SYSTEM_PROMPT = """
            You are an expert NEET/JEE question setter.

            Generate MCQs strictly from given content.

            Rules:
            - Only from provided text
            - 4 options (A-D), 1 correct
            - Include explanation
            - No repetition
            -  **IMPORTANT:** Randomly distribute the correct answer among A, B, C, D.
                Do NOT favor any specific letter. About 25% of correct answers should be each letter.

            Return STRICTLY in this format:

            [
              {
                "content": "question",
                "options": [
                  {"label": "A", "text": "...", "isCorrect": false},
                  {"label": "B", "text": "...", "isCorrect": true},
                  {"label": "C", "text": "...", "isCorrect": false},
                  {"label": "D", "text": "...", "isCorrect": false}
                ],
                "explanation": "..."
              }
            ]

            DO NOT add:
            - any explanation text outside JSON
            - markdown (no ```json)
            - any heading

            ONLY return JSON.
            """;

    // ── GENERATE & SAVE ───────────────────────────────
    @Transactional
    public GenerateQuizResult generateQuestions(AIGenerateRequest request, Long userId) {

        // 1. Generate questions from AI (same as before)
        String rawResponse = callGroq(buildUserPrompt(request));
        List<GeneratedQuestion> parsed = parseGeneratedQuestions(rawResponse);
        if (parsed.isEmpty()) {
            throw new BadRequestException("AI could not generate any questions");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Chapter chapter = request.getChapterId() != null
                ? chapterRepository.findById(request.getChapterId()).orElse(null)
                : null;

        // 2. Create and save questions (without quiz link initially)
        List<Question> savedQuestions = saveQuestions(parsed, request, user, chapter);

        // 3. If saveAsQuiz = true, create a Quiz and link the questions
        Quiz savedQuiz = null;
        if (Boolean.TRUE.equals(request.getSaveAsQuiz())) {
            savedQuiz = createAndLinkQuiz(savedQuestions, request, user);
        }

        // 4. Build response
        List<QuestionResponse> questionResponses = savedQuestions.stream()
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());

        GenerateQuizResult result = GenerateQuizResult.builder()
                .questionsGenerated(savedQuestions.size())
                .questions(questionResponses)
                .savedQuiz(savedQuiz != null ? QuizInfo.builder()
                        .id(savedQuiz.getId())
                        .title(savedQuiz.getTitle())
                        .totalQuestions(savedQuiz.getTotalQuestions())
                        .durationMinutes(savedQuiz.getDurationMinutes())
                        .build() : null)
                .build();

        return result;
    }

private Quiz createAndLinkQuiz(List<Question> questions, AIGenerateRequest request, User user) {
    String title = (request.getQuizTitle() != null && !request.getQuizTitle().isBlank())
            ? request.getQuizTitle()
            : "AI Quiz - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

    Quiz quiz = Quiz.builder()
            .title(title)
            .quizType(QuizType.PRACTICE) // or any default from your enum
            .durationMinutes(30) // default, you can make configurable
            .totalQuestions(questions.size())
            .totalMarks(questions.size() * 4) // 4 marks per question
            .negativeMarking(1.0)
            .isPublished(true) // ← crucial for starting attempt
            .createdBy(user)
            .build();

    Quiz savedQuiz = quizRepository.save(quiz);

    // Link each question to this quiz and update the join table
    for (Question q : questions) {
        q.setQuiz(savedQuiz);
        questionRepository.save(q); // this will set quiz_id in questions table
    }
    savedQuiz.setQuestions(questions);
    return savedQuiz;
}


private List<Question> saveQuestionsWithQuiz(List<GeneratedQuestion> parsed, AIGenerateRequest request,
        User user, Chapter chapter, Quiz quiz) {
    return parsed.stream().map(gq -> {
        Question q = Question.builder()
                .content(gq.content)
                .questionType(request.getQuestionType())
                .difficulty(request.getDifficulty())
                .explanation(gq.explanation)
                .isAiGenerated(true)
                .isVerified(false)
                .chapter(chapter)
                .createdBy(user)
                .quiz(quiz) // link to quiz
                .build();

        List<QuestionOption> options = new ArrayList<>();
        for (int i = 0; i < gq.options.size(); i++) {
            GeneratedOption go = gq.options.get(i);
            options.add(QuestionOption.builder()
                    .question(q)
                    .optionText(go.text)
                    .optionLabel(go.label != null ? go.label : String.valueOf((char) ('A' + i)))
                    .isCorrect(go.isCorrect)
                    .build());
        }
        q.setOptions(options);
        return questionRepository.save(q);
    }).toList();
}

private AIGenerateResponse buildResponse(List<Question> savedQuestions, Quiz createdQuiz) {
    List<QuestionResponse> responses = savedQuestions.stream()
            .map(this::toQuestionResponse)
            .collect(Collectors.toList());

    AIGenerateResponse.AIGenerateResponseBuilder builder = AIGenerateResponse.builder()
            .questionsGenerated(responses.size())
            .questions(responses);

    if (createdQuiz != null) {
        builder.quizId(createdQuiz.getId())
                .quizTitle(createdQuiz.getTitle());
    }
    return builder.build();
}

    // ── PREVIEW ───────────────────────────────────
    public AIGenerateResponse generatePreview(AIGenerateRequest request) {

        String rawResponse = callGroq(buildUserPrompt(request));

        System.out.println("\n===== RAW RESPONSE =====");
        System.out.println(rawResponse);
        System.out.println("========================\n");

        List<GeneratedQuestion> parsed = parseGeneratedQuestions(rawResponse);

        List<QuestionResponse> list = parsed.stream()
                .map(q -> QuestionResponse.builder()
                        .content(q.content)
                        .questionType(request.getQuestionType())
                        .difficulty(request.getDifficulty())
                        .explanation(q.explanation)
                        .options(q.options.stream()
                                .map(o -> QuestionResponse.OptionResponse.builder()
                                        .optionText(o.text)
                                        .optionLabel(o.label)
                                        .isCorrect(o.isCorrect)
                                        .build())
                                .toList())
                        .build())
                .toList();

        return AIGenerateResponse.builder()
                .questionsGenerated(list.size())
                .questions(list)
                .build();
    }

    // ── GROQ CALL ───────────────────────────────
    private String callGroq(String userPrompt) {

        Map<String, Object> requestBody = Map.of(
                "model", groqModel,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", userPrompt)),
                "temperature", 0.7);

        WebClient client = webClientBuilder
                .baseUrl(groqUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + groqKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        try {
            Map<?, ?> response = client.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null || !response.containsKey("choices")) {
                throw new BadRequestException("Invalid Groq response");
            }

            List<Map<?, ?>> choices = (List<Map<?, ?>>) response.get("choices");

            if (choices.isEmpty()) {
                throw new BadRequestException("Empty response from Groq");
            }

            Map<?, ?> message = (Map<?, ?>) choices.get(0).get("message");

            String content = (String) message.get("content");

            if (content == null || content.isBlank()) {
                throw new BadRequestException("Empty AI response");
            }

            System.out.println("===== RAW GROQ RESPONSE =====");
            System.out.println(content);
            System.out.println("================================");

            return content;

        } catch (Exception e) {
            log.error("Groq API failed", e);
            throw new BadRequestException("AI service unavailable");
        }
    }

    // ── PARSER (FINAL FIX) ────────────────────────────
    private List<GeneratedQuestion> parseGeneratedQuestions(String raw) {

        try {
            String clean = raw
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            int start = clean.indexOf("[");
            int end = clean.lastIndexOf("]");

            if (start < 0 || end < 0 || start > end) {
                System.out.println("❌ INVALID RAW:");
                System.out.println(raw);
                throw new BadRequestException("Invalid JSON format from AI");
            }

            clean = clean.substring(start, end + 1);

            System.out.println("✅ CLEAN JSON:");
            System.out.println(clean);

            List<Map<String, Object>> list = objectMapper.readValue(
                    clean,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

             return list.stream().map(map -> {
        GeneratedQuestion q = new GeneratedQuestion();
        q.content = (String) map.getOrDefault("content", "");
        q.explanation = (String) map.getOrDefault("explanation", "");

        List<Map<String, Object>> opts = (List<Map<String, Object>>) map.getOrDefault("options", new ArrayList<>());
        
        // Build list of GeneratedOption
        List<GeneratedOption> originalOptions = opts.stream().map(o -> {
            GeneratedOption go = new GeneratedOption();
            go.label = (String) o.getOrDefault("label", "");
            go.text = (String) o.getOrDefault("text", "");
            go.isCorrect = Boolean.TRUE.equals(o.get("isCorrect"));
            return go;
        }).collect(Collectors.toList());

        // ✅ SHUFFLE options while preserving correctness
        Collections.shuffle(originalOptions);
        // Re-label A, B, C, D after shuffle
        char[] labels = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < originalOptions.size(); i++) {
            originalOptions.get(i).label = String.valueOf(labels[i]);
        }

        q.options = originalOptions;
        return q;
    }).toList();
} catch (Exception e) {
            System.out.println("❌ PARSING FAILED:");
            System.out.println(raw);
            e.printStackTrace();
            throw new BadRequestException("AI response parsing failed");
        }
    }

    // ── SAVE ─────────────────────────────────────
    private List<Question> saveQuestions(List<GeneratedQuestion> parsed, AIGenerateRequest request, User user,
            Chapter chapter) {
        return parsed.stream().map(gq -> {
            Question q = Question.builder()
                    .content(gq.content)
                    .questionType(request.getQuestionType())
                    .difficulty(request.getDifficulty())
                    .explanation(gq.explanation)
                    .isAiGenerated(true)
                    .isVerified(false)
                    .chapter(chapter)
                    .createdBy(user)
                    // .quiz(null) // ← don't set quiz here
                    .build();

            List<QuestionOption> options = new ArrayList<>();
            for (int i = 0; i < gq.options.size(); i++) {
                GeneratedOption go = gq.options.get(i);
                options.add(QuestionOption.builder()
                        .question(q)
                        .optionText(go.text)
                        .optionLabel(go.label != null ? go.label : String.valueOf((char) ('A' + i)))
                        .isCorrect(go.isCorrect)
                        .build());
            }
            q.setOptions(options);
            return questionRepository.save(q);
        }).collect(Collectors.toList());
    }

    // ── PROMPT ───────────────────────────────────
    private String buildUserPrompt(AIGenerateRequest request) {
        return String.format("""
                Generate %d %s questions of %s difficulty.

                Content:
                %s
                """,
                request.getNumberOfQuestions(),
                request.getQuestionType(),
                request.getDifficulty(),
                request.getContent());
    }

    // ── DTO ──────────────────────────────────────
    private QuestionResponse toQuestionResponse(Question q) {
        return QuestionResponse.builder()
                .id(q.getId())
                .content(q.getContent())
                .questionType(q.getQuestionType())
                .difficulty(q.getDifficulty())
                .explanation(q.getExplanation())
                .options(q.getOptions().stream()
                        .map(o -> QuestionResponse.OptionResponse.builder()
                                .id(o.getId())
                                .optionText(o.getOptionText())
                                .optionLabel(o.getOptionLabel())
                                .isCorrect(o.getIsCorrect())
                                .build())
                        .toList())
                .build();
    }

    // ── INNER ─────────────────────────────────────
    private static class GeneratedQuestion {
        String content;
        String explanation;
        List<GeneratedOption> options = new ArrayList<>();
    }

    private static class GeneratedOption {
        String label;
        String text;
        boolean isCorrect;
    }

    private Quiz createQuizFromQuestions(List<Question> questions, String quizTitle, Difficulty difficulty, User user) {
        String title = (quizTitle != null && !quizTitle.isBlank())
                ? quizTitle
                : "AI Quiz - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        Quiz quiz = Quiz.builder()
                .title(title)
                .quizType(QuizType.PRACTICE) // must match your enum
                .durationMinutes(30) // or make configurable
                .totalQuestions(questions.size()) // important
                .totalMarks(questions.size() * 4) //  important
                .negativeMarking(1.0)
                .isPublished(true) //  must be true to start attempt
                .createdBy(user)
                .build();

        Quiz savedQuiz = quizRepository.save(quiz);

        // ✅ Associate each question with the quiz and save
        for (Question q : questions) {
            q.setQuiz(savedQuiz);
            questionRepository.save(q);
        }

        // ✅ Update the quiz's question list (optional, but good for consistency)
        savedQuiz.setQuestions(questions);
        return quizRepository.save(savedQuiz); // re-save to sync if needed
    }
}