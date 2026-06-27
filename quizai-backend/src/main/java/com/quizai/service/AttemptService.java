package com.quizai.service;

import com.quizai.dto.request.SubmitAttemptRequest;
import com.quizai.dto.response.*;
import com.quizai.entity.*;
import com.quizai.entity.enums.NotificationType;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.exception.BadRequestException;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttemptService {

    private final QuizAttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final UserAnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final TestSubmissionService testSubmissionService;
    private final TestAssignmentRepository testAssignmentRepository;
    private final StudentClassroomRepository studentClassroomRepository;

    // ── START a quiz attempt ──────────────────────────────────────────────
    public QuizAttemptStartResponse startAttempt(Long quizId, Long userId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));


                List<TestAssignment> assignments = testAssignmentRepository.findByQuizIdAndIsActiveTrue(quizId);

                if (!assignments.isEmpty()) {
                        // This quiz is classroom-restricted
                        boolean hasAccess = assignments.stream().anyMatch(assignment -> studentClassroomRepository
                                        .existsByStudentIdAndClassroomId(userId, assignment.getClassroom().getId()));

                        if (!hasAccess) {
                                throw new BadRequestException("This test is not available to you");
                        }
                }


        if (!Boolean.TRUE.equals(quiz.getIsPublished())) {
            throw new BadRequestException("This quiz is not available");
        }

        if (attemptRepository.existsByUser_IdAndQuiz_IdAndStatus(
                userId, quizId, AttemptStatus.IN_PROGRESS)) {
            throw new BadRequestException(
                    "You have an in-progress attempt for this quiz. Please submit it first.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .startedAt(LocalDateTime.now())
                .status(AttemptStatus.IN_PROGRESS)
                .build();

        QuizAttempt saved = attemptRepository.save(attempt);

        Double marksPerQuestion = resolveMarksPerQuestion(quiz);
        AtomicInteger order = new AtomicInteger(1);

        List<QuizQuestionResponse> questions = quiz.getQuestions().stream()
                .sorted(Comparator.comparing(Question::getId))
                .map(q -> toQuizQuestionResponse(q, order.getAndIncrement(), false, marksPerQuestion))
                .collect(Collectors.toList());

        log.info("Attempt {} started for quiz {} by user {}", saved.getId(), quizId, userId);

        return QuizAttemptStartResponse.builder()
                .attemptId(saved.getId())
                .quizId(quiz.getId())
                .quizTitle(quiz.getTitle())
                .durationMinutes(quiz.getDurationMinutes())
                .totalQuestions(quiz.getTotalQuestions())
                .marksPerQuestion(marksPerQuestion)
                .negativeMarking(quiz.getNegativeMarking())
                .questions(questions)
                .startedAt(saved.getStartedAt())
                .build();
    }

    // ── SUBMIT attempt ───────────────────────────────────────────────
    public AttemptResultResponse submitAttempt(SubmitAttemptRequest request, Long userId) {

        QuizAttempt attempt = attemptRepository.findByIdAndUser_Id(request.getAttemptId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("This attempt has already been submitted");
        }

        Quiz quiz = attempt.getQuiz();
        Double marksPerQuestion = resolveMarksPerQuestion(quiz);

        Map<Long, Long> correctOptionMap = new HashMap<>();
        quiz.getQuestions().forEach(q -> {
            q.getOptions().stream()
                    .filter(o -> Boolean.TRUE.equals(o.getIsCorrect()))
                    .findFirst()
                    .ifPresent(opt -> correctOptionMap.put(q.getId(), opt.getId()));
        });

        int correct = 0, wrong = 0, skipped = 0;
        List<UserAnswer> userAnswers = new ArrayList<>();

        for (SubmitAttemptRequest.AnswerItem entry : request.getAnswers()) {

            Question question = questionRepository.findById(entry.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question", entry.getQuestionId()));

            boolean isSkipped = entry.getSelectedOptionId() == null;
            boolean isCorrect = !isSkipped &&
                    Objects.equals(entry.getSelectedOptionId(),
                            correctOptionMap.get(entry.getQuestionId()));

            UserAnswer ua = UserAnswer.builder()
                    .attempt(attempt)
                    .question(question)
                    .isCorrect(isSkipped ? null : isCorrect)
                    .timeSpentSeconds(entry.getTimeSpentSeconds())
                    .build();

            if (!isSkipped) {
                QuestionOption opt = question.getOptions().stream()
                        .filter(o -> o.getId().equals(entry.getSelectedOptionId()))
                        .findFirst()
                        .orElseThrow(() -> new BadRequestException("Invalid option ID"));

                ua.setSelectedOption(opt);
            }

            userAnswers.add(ua);

            if (isSkipped)
                skipped++;
            else if (isCorrect)
                correct++;
            else
                wrong++;
        }

        double score = (correct * marksPerQuestion)
                - (wrong * quiz.getNegativeMarking());

        double percentage = (quiz.getTotalMarks() != null && quiz.getTotalMarks() > 0)
                ? ((double) correct * marksPerQuestion / quiz.getTotalMarks()) * 100
                : 0;

        int timeTaken = (int) ChronoUnit.SECONDS.between(
                attempt.getStartedAt(), LocalDateTime.now());

        int rank = calculateRank(quiz.getId(), score);

        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setTimeTakenSeconds(timeTaken);
        attempt.setScore(score);
        attempt.setCorrectCount(correct);
        attempt.setWrongCount(wrong);
        attempt.setSkippedCount(skipped);
        attempt.setPercentage(percentage);
        attempt.setRankAtTime(rank);
        attempt.getAnswers().addAll(userAnswers);

        attemptRepository.save(attempt);

        User user = attempt.getUser();

        notificationService.createNotification(
                user,
                "Quiz Completed 🎉",
                String.format("You scored %.1f%% on %s", percentage, quiz.getTitle()),
                NotificationType.SUCCESS);

        try {
                testSubmissionService.recordSubmission(
                                quiz.getId(),
                                userId,
                                attempt.getId(),
                                score,
                                Math.max(0, percentage));
        } catch (Exception e) {
                log.warn("Failed to record test submission for tracking: {}", e.getMessage());
        }


        List<AttemptResultResponse.AnswerReview> review = buildReview(userAnswers, correctOptionMap);

        return AttemptResultResponse.builder()
                        .attemptId(attempt.getId())
                        .quizId(quiz.getId())
                        .quizTitle(quiz.getTitle())
                        .score(score)
                        .percentage(Math.max(0, percentage))
                        .correctCount(correct)
                        .wrongCount(wrong)
                        .skippedCount(skipped)
                        .timeTakenSeconds(timeTaken)
                        .rankAtTime(rank)
                        .status(attempt.getStatus())
                        .submittedAt(attempt.getSubmittedAt())
                        .answerReviews(review)
                        .build();
    }

    // ── other methods unchanged ───────────────────────────────────────────

    @Transactional(readOnly = true)
    public PageResponse<RecentAttemptResponse> getHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<QuizAttempt> attempts = attemptRepository.findByUser_IdOrderByStartedAtDesc(userId, pageable);

        List<RecentAttemptResponse> list = attempts.getContent().stream()
                .map(a -> RecentAttemptResponse.builder()
                        .attemptId(a.getId())
                        .quizTitle(a.getQuiz().getTitle())
                        .subjectName(a.getQuiz().getSubject() != null
                                ? a.getQuiz().getSubject().getName()
                                : "General")
                        .score(a.getScore() != null ? a.getScore() : 0)
                        .percentage(a.getPercentage() != null ? a.getPercentage() : 0)
                        .status(a.getStatus().name())
                        .submittedAt(a.getSubmittedAt())
                        .build())
                .collect(Collectors.toList());

        return PageResponse.<RecentAttemptResponse>builder()
                .content(list)
                .page(attempts.getNumber())
                .size(attempts.getSize())
                .totalElements(attempts.getTotalElements())
                .totalPages(attempts.getTotalPages())
                .last(attempts.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public AttemptResultResponse getResult(Long attemptId, Long userId) {
        QuizAttempt attempt = attemptRepository.findByIdAndUser_Id(attemptId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Attempt is still in progress");
        }

        List<UserAnswer> answers = answerRepository.findByAttemptId(attemptId);

        Map<Long, Long> correctOptionMap = new HashMap<>();
        attempt.getQuiz().getQuestions().forEach(q -> q.getOptions().stream()
                .filter(o -> Boolean.TRUE.equals(o.getIsCorrect()))
                .findFirst()
                .ifPresent(opt -> correctOptionMap.put(q.getId(), opt.getId())));

        return AttemptResultResponse.builder()
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .quizTitle(attempt.getQuiz().getTitle())
                .score(attempt.getScore())
                .percentage(attempt.getPercentage())
                .correctCount(attempt.getCorrectCount())
                .wrongCount(attempt.getWrongCount())
                .skippedCount(attempt.getSkippedCount())
                .timeTakenSeconds(attempt.getTimeTakenSeconds())
                .rankAtTime(attempt.getRankAtTime() != null ? attempt.getRankAtTime() : 0)
                .status(attempt.getStatus())
                .submittedAt(attempt.getSubmittedAt())
                .answerReviews(buildReview(answers, correctOptionMap))
                .build();
    }

    // ── helpers unchanged ───────────────────────────────────────────

    private List<AttemptResultResponse.AnswerReview> buildReview(
            List<UserAnswer> answers,
            Map<Long, Long> correctMap) {
        return answers.stream().map(ua -> {

            List<QuestionResponse.OptionResponse> options = ua.getQuestion().getOptions().stream()
                    .map(o -> QuestionResponse.OptionResponse.builder()
                            .id(o.getId())
                            .optionText(o.getOptionText())
                            .optionLabel(o.getOptionLabel())
                            .isCorrect(o.getIsCorrect())
                            .build())
                    .collect(Collectors.toList());

            return AttemptResultResponse.AnswerReview.builder()
                    .questionId(ua.getQuestion().getId())
                    .questionContent(ua.getQuestion().getContent())
                    .questionType(ua.getQuestion().getQuestionType())
                    .difficulty(ua.getQuestion().getDifficulty())
                    .selectedOptionId(ua.getSelectedOption() != null
                            ? ua.getSelectedOption().getId()
                            : null)
                    .correctOptionId(correctMap.get(ua.getQuestion().getId()))
                    .isCorrect(Boolean.TRUE.equals(ua.getIsCorrect()))
                    .isSkipped(ua.getSelectedOption() == null)
                    .isBookmarked(Boolean.TRUE.equals(ua.getIsBookmarked()))
                    .explanation(ua.getQuestion().getExplanation())
                    .options(options)
                    .build();
        }).collect(Collectors.toList());
    }

    private QuizQuestionResponse toQuizQuestionResponse(
            Question question,
            Integer orderIndex,
            boolean revealAnswers,
            Double marksPerQuestion) {
        List<OptionResponse> options = question.getOptions().stream()
                .map(o -> OptionResponse.builder()
                        .id(o.getId())
                        .optionText(o.getOptionText())
                        .optionLabel(o.getOptionLabel())
                        .correct(revealAnswers && Boolean.TRUE.equals(o.getIsCorrect()))
                        .build())
                .collect(Collectors.toList());

        return QuizQuestionResponse.builder()
                .questionId(question.getId())
                .orderIndex(orderIndex)
                .content(question.getContent())
                .questionType(question.getQuestionType().name())
                .difficulty(question.getDifficulty().name())
                .marks(marksPerQuestion)
                .options(options)
                .build();
    }

    private int calculateRank(Long quizId, double score) {
        List<QuizAttempt> attempts = attemptRepository.findAll().stream()
                .filter(a -> a.getQuiz() != null && Objects.equals(a.getQuiz().getId(), quizId))
                .filter(a -> a.getStatus() == AttemptStatus.COMPLETED)
                .collect(Collectors.toList());

        int rank = 1;
        for (QuizAttempt a : attempts) {
            if (a.getScore() != null && a.getScore() > score) {
                rank++;
            }
        }
        return rank;
    }

    private Double resolveMarksPerQuestion(Quiz quiz) {
        if (quiz.getTotalQuestions() != null && quiz.getTotalQuestions() > 0
                && quiz.getTotalMarks() != null) {
            return (double) quiz.getTotalMarks() / quiz.getTotalQuestions();
        }
        return 0.0;
    }
}