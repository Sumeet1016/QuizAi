package com.quizai.service;

import com.quizai.dto.request.SubmitAttemptRequest;
import com.quizai.dto.response.*;
import com.quizai.entity.*;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.repository.QuizAttemptRepository;
import com.quizai.repository.QuizRepository;
import com.quizai.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttemptService {

    private final QuizAttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    // =========================================================
    // START ATTEMPT
    // =========================================================

    @Transactional
    public QuizAttemptStartResponse startAttempt(Long quizId, Long userId) {

        log.info(
                "Starting quiz attempt. Quiz ID: {}, User ID: {}",
                quizId,
                userId
        );

        // -----------------------------------------------------
        // 1. Find quiz
        // -----------------------------------------------------

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() ->
                        new RuntimeException("Quiz not found with id: " + quizId)
                );

        // -----------------------------------------------------
        // 2. Check existing active attempt
        // -----------------------------------------------------

        Optional<QuizAttempt> existingActive =
                attemptRepository.findByUser_IdAndQuiz_IdAndStatus(
                        userId,
                        quizId,
                        AttemptStatus.IN_PROGRESS
                );

        if (existingActive.isPresent()) {

            QuizAttempt existing = existingActive.get();

            log.info(
                    "Reusing existing active attempt: {} for user {} quiz {}",
                    existing.getId(),
                    userId,
                    quizId
            );

            return buildStartResponse(existing, quiz);
        }

        // -----------------------------------------------------
        // 3. Find user
        // -----------------------------------------------------

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id: " + userId)
                );

        // -----------------------------------------------------
        // 4. Create new attempt
        // -----------------------------------------------------

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .startedAt(LocalDateTime.now())
                .status(AttemptStatus.IN_PROGRESS)
                .answers(new ArrayList<>())
                .build();

        QuizAttempt savedAttempt = attemptRepository.save(attempt);

        log.info(
                "Created new quiz attempt: {} for user {} quiz {}",
                savedAttempt.getId(),
                userId,
                quizId
        );

        return buildStartResponse(savedAttempt, quiz);
    }

    // =========================================================
    // SUBMIT ATTEMPT
    // =========================================================

    @Transactional
    public AttemptResultResponse submitAttempt(
            SubmitAttemptRequest request,
            Long userId
    ) {

        if (request == null) {
            throw new RuntimeException("Submit request cannot be null");
        }

        if (request.getAttemptId() == null) {
            throw new RuntimeException("Attempt ID is required");
        }

        Long attemptId = request.getAttemptId();

        log.info(
                "Submitting attempt {} for user {}",
                attemptId,
                userId
        );

        // =====================================================
        // 1. FIND ATTEMPT
        // =====================================================

        QuizAttempt attempt = attemptRepository
                .findByIdAndUser_Id(attemptId, userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Attempt not found or unauthorized"
                        )
                );

        // =====================================================
        // 2. VALIDATE ATTEMPT STATUS
        // =====================================================

        if (attempt.getStatus() == AttemptStatus.COMPLETED) {

            log.warn(
                    "Attempt {} has already been submitted",
                    attemptId
            );

            throw new RuntimeException(
                    "Attempt already submitted"
            );
        }

        if (attempt.getStatus() == AttemptStatus.ABANDONED) {

            log.warn(
                    "Attempt {} is abandoned",
                    attemptId
            );

            throw new RuntimeException(
                    "Cannot submit abandoned attempt"
            );
        }

        // =====================================================
        // 3. GET QUIZ
        // =====================================================

        Quiz quiz = attempt.getQuiz();

        if (quiz == null) {
            throw new RuntimeException(
                    "Quiz associated with attempt not found"
            );
        }

        List<Question> questions = quiz.getQuestions();

        if (questions == null) {
            questions = new ArrayList<>();
        }

        // =====================================================
        // 4. CREATE QUESTION MAP
        // =====================================================

        Map<Long, Question> questionMap = questions
                .stream()
                .filter(Objects::nonNull)
                .filter(q -> q.getId() != null)
                .collect(Collectors.toMap(
                        Question::getId,
                        q -> q,
                        (existing, replacement) -> existing
                ));

        // =====================================================
        // 5. PREPARE ANSWERS
        // =====================================================

        List<UserAnswer> newAnswers = new ArrayList<>();

        int correctCount = 0;
        int wrongCount = 0;
        int skippedCount = 0;

        double totalScore = 0.0;

        // Protect against null answers
        List<SubmitAttemptRequest.AnswerRequest> submittedAnswers =
                request.getAnswers() != null
                        ? request.getAnswers()
                        : Collections.emptyList();

        // =====================================================
        // 6. PROCESS EACH ANSWER
        // =====================================================

        for (SubmitAttemptRequest.AnswerRequest answerReq
                : submittedAnswers) {

            if (answerReq == null) {
                continue;
            }

            if (answerReq.getQuestionId() == null) {

                log.warn(
                        "Skipping answer because questionId is null"
                );

                continue;
            }

            // -------------------------------------------------
            // Find question
            // -------------------------------------------------

            Question question =
                    questionMap.get(answerReq.getQuestionId());

            if (question == null) {

                log.warn(
                        "Question {} does not belong to quiz {}",
                        answerReq.getQuestionId(),
                        quiz.getId()
                );

                continue;
            }

            // -------------------------------------------------
            // Find correct option
            // -------------------------------------------------

            Long correctOptionId = null;

            if (question.getOptions() != null) {

                correctOptionId = question
                        .getOptions()
                        .stream()
                        .filter(Objects::nonNull)
                        .filter(option ->
                                Boolean.TRUE.equals(
                                        option.getIsCorrect()
                                )
                        )
                        .map(QuestionOption::getId)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
            }

            // -------------------------------------------------
            // Selected option
            // -------------------------------------------------

            Long selectedOptionId =
                    answerReq.getSelectedOptionId();

            // -------------------------------------------------
            // Determine correctness
            // -------------------------------------------------

            boolean isSkipped =
                    selectedOptionId == null;

            boolean isCorrect =
                    !isSkipped
                            && correctOptionId != null
                            && correctOptionId.equals(
                                    selectedOptionId
                            );

            // -------------------------------------------------
            // Create UserAnswer
            // -------------------------------------------------

            UserAnswer userAnswer = UserAnswer.builder()
                    .attempt(attempt)
                    .question(question)
                    .selectedOptionId(selectedOptionId)
                    .isCorrect(isCorrect)
                    .isSkipped(isSkipped)
                    .build();

            newAnswers.add(userAnswer);

            // -------------------------------------------------
            // Calculate score
            // -------------------------------------------------

            if (isSkipped) {

                skippedCount++;

            } else if (isCorrect) {

                correctCount++;

                // +4 for correct
                totalScore += 4.0;

            } else {

                wrongCount++;

                // -1 for wrong
                totalScore -= 1.0;
            }
        }

        // =====================================================
        // 7. UPDATE MANAGED ANSWERS COLLECTION
        // =====================================================
        //
        // IMPORTANT:
        //
        // NEVER DO:
        //
        // attempt.setAnswers(newAnswers);
        //
        // Because answers uses:
        //
        // cascade = ALL
        // orphanRemoval = true
        //
        // Hibernate manages the existing collection.
        //
        // Replacing it causes:
        //
        // "A collection with cascade="all-delete-orphan"
        // was no longer referenced..."
        //
        // =====================================================

        attempt.getAnswers().clear();

        for (UserAnswer answer : newAnswers) {

            // Maintain both sides of relationship
            answer.setAttempt(attempt);

            attempt.getAnswers().add(answer);
        }

        // =====================================================
        // 8. UPDATE ATTEMPT STATISTICS
        // =====================================================

        attempt.setCorrectCount(correctCount);

        attempt.setWrongCount(wrongCount);

        attempt.setSkippedCount(skippedCount);

        attempt.setScore(totalScore);

        // -----------------------------------------------------
        // Calculate percentage safely
        // -----------------------------------------------------

        double percentage = 0.0;

        if (!questions.isEmpty()) {

            double maximumScore =
                    questions.size() * 4.0;

            percentage =
                    (totalScore / maximumScore) * 100.0;
        }

        attempt.setPercentage(percentage);

        // =====================================================
        // 9. SET COMPLETED STATUS
        // =====================================================

        attempt.setStatus(
                AttemptStatus.COMPLETED
        );

        attempt.setSubmittedAt(
                LocalDateTime.now()
        );

        // =====================================================
        // 10. CALCULATE TIME TAKEN
        // =====================================================

        if (attempt.getStartedAt() != null) {

            long seconds = Duration
                    .between(
                            attempt.getStartedAt(),
                            LocalDateTime.now()
                    )
                    .getSeconds();

            attempt.setTimeTakenSeconds(
                    (int) Math.max(seconds, 0)
            );
        }

        // =====================================================
        // 11. SAVE ATTEMPT
        // =====================================================
        //
        // CascadeType.ALL will save UserAnswer objects.
        //
        // We DO NOT call:
        //
        // userAnswerRepository.saveAll(...)
        //
        // =====================================================

        attemptRepository.save(attempt);

        // =====================================================
        // 12. CALCULATE RANK
        // =====================================================

        int rank = calculateRank(
                attempt.getQuiz().getId(),
                attempt.getScore()
        );

        attempt.setRankAtTime(rank);

        // Save rank
        attemptRepository.save(attempt);

        // =====================================================
        // 13. LOG SUCCESS
        // =====================================================

        log.info(
                "✅ Attempt {} completed successfully. " +
                        "Score: {}, Correct: {}, Wrong: {}, " +
                        "Skipped: {}, Percentage: {}, Rank: {}",
                attemptId,
                totalScore,
                correctCount,
                wrongCount,
                skippedCount,
                percentage,
                rank
        );

        // =====================================================
        // 14. RETURN RESULT
        // =====================================================

        return buildResultResponse(attempt);
    }

    // =========================================================
    // GET RESULT
    // =========================================================

    @Transactional(readOnly = true)
    public AttemptResultResponse getResult(
            Long attemptId,
            Long userId
    ) {

        QuizAttempt attempt =
                attemptRepository
                        .findByIdAndUser_Id(
                                attemptId,
                                userId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Attempt not found or unauthorized"
                                )
                        );

        if (attempt.getStatus()
                != AttemptStatus.COMPLETED) {

            throw new RuntimeException(
                    "Attempt not completed yet"
            );
        }

        return buildResultResponse(attempt);
    }

    // =========================================================
    // GET HISTORY
    // =========================================================

    @Transactional(readOnly = true)
    public PageResponse<RecentAttemptResponse> getHistory(
            Long userId,
            int page,
            int size
    ) {

        Pageable pageable =
                PageRequest.of(page, size);

        Page<QuizAttempt> attempts =
                attemptRepository
                        .findByUser_IdOrderByStartedAtDesc(
                                userId,
                                pageable
                        );

        List<RecentAttemptResponse> content =
                attempts
                        .getContent()
                        .stream()
                        .map(this::buildRecentResponse)
                        .collect(Collectors.toList());

        return PageResponse
                .<RecentAttemptResponse>builder()
                .content(content)
                .pageNumber(attempts.getNumber())
                .pageSize(attempts.getSize())
                .totalElements(
                        attempts.getTotalElements()
                )
                .totalPages(
                        attempts.getTotalPages()
                )
                .last(
                        attempts.isLast()
                )
                .build();
    }

    // =========================================================
    // BUILD START RESPONSE
    // =========================================================

    private QuizAttemptStartResponse buildStartResponse(
            QuizAttempt attempt,
            Quiz quiz
    ) {

        List<QuizAttemptStartResponse.QuestionDTO>
                questionDTOs =
                quiz.getQuestions()
                        .stream()
                        .map(q -> {

                            List<QuizAttemptStartResponse.OptionDTO>
                                    optionDTOs =
                                    q.getOptions()
                                            .stream()
                                            .map(opt ->
                                                    QuizAttemptStartResponse
                                                            .OptionDTO
                                                            .builder()
                                                            .id(opt.getId())
                                                            .optionText(
                                                                    opt.getOptionText()
                                                            )
                                                            .optionLabel(
                                                                    opt.getOptionLabel()
                                                            )
                                                            .build()
                                            )
                                            .collect(
                                                    Collectors.toList()
                                            );

                            return QuizAttemptStartResponse
                                    .QuestionDTO
                                    .builder()
                                    .id(q.getId())
                                    .content(q.getContent())
                                    .questionType(
                                            q.getQuestionType()
                                    )
                                    .difficulty(
                                            q.getDifficulty()
                                    )
                                    .options(optionDTOs)
                                    .build();
                        })
                        .collect(Collectors.toList());

        return QuizAttemptStartResponse
                .builder()
                .attemptId(attempt.getId())
                .quizId(quiz.getId())
                .quizTitle(quiz.getTitle())
                .totalQuestions(
                        quiz.getTotalQuestions()
                )
                .durationMinutes(
                        quiz.getDurationMinutes()
                )
                .questions(questionDTOs)
                .startedAt(attempt.getStartedAt())
                .build();
    }

    // =========================================================
    // BUILD RESULT RESPONSE
    // =========================================================

    private AttemptResultResponse buildResultResponse(
            QuizAttempt attempt
    ) {

        List<AttemptResultResponse.AnswerReview>
                reviews = new ArrayList<>();

        // -----------------------------------------------------
        // Process answers
        // -----------------------------------------------------

        if (attempt.getAnswers() != null) {

            reviews = attempt
                    .getAnswers()
                    .stream()
                    .filter(Objects::nonNull)
                    .map(ua -> {

                        Question q =
                                ua.getQuestion();

                        if (q == null) {
                            return null;
                        }

                        // -------------------------------------
                        // Find correct option
                        // -------------------------------------

                        Long correctOptionId = null;

                        if (q.getOptions() != null) {

                            correctOptionId =
                                    q.getOptions()
                                            .stream()
                                            .filter(Objects::nonNull)
                                            .filter(option ->
                                                    Boolean.TRUE.equals(
                                                            option.getIsCorrect()
                                                    )
                                            )
                                            .map(
                                                    QuestionOption::getId
                                            )
                                            .filter(
                                                    Objects::nonNull
                                            )
                                            .findFirst()
                                            .orElse(null);
                        }

                        // -------------------------------------
                        // Build option responses
                        // -------------------------------------

                        List<QuestionResponse.OptionResponse>
                                optionResponses =
                                new ArrayList<>();

                        if (q.getOptions() != null) {

                            optionResponses =
                                    q.getOptions()
                                            .stream()
                                            .map(opt ->
                                                    QuestionResponse
                                                            .OptionResponse
                                                            .builder()
                                                            .id(opt.getId())
                                                            .optionText(
                                                                    opt.getOptionText()
                                                            )
                                                            .optionLabel(
                                                                    opt.getOptionLabel()
                                                            )
                                                            .isCorrect(
                                                                    opt.getIsCorrect()
                                                            )
                                                            .build()
                                            )
                                            .collect(
                                                    Collectors.toList()
                                            );
                        }

                        // -------------------------------------
                        // Build answer review
                        // -------------------------------------

                        return AttemptResultResponse
                                .AnswerReview
                                .builder()
                                .questionId(q.getId())
                                .questionContent(
                                        q.getContent()
                                )
                                .questionType(
                                        q.getQuestionType()
                                )
                                .difficulty(
                                        q.getDifficulty()
                                )
                                .explanation(
                                        q.getExplanation()
                                )
                                .selectedOptionId(
                                        ua.getSelectedOptionId()
                                )
                                .correctOptionId(
                                        correctOptionId
                                )
                                .isCorrect(
                                        ua.getIsCorrect()
                                )
                                .isSkipped(
                                        ua.getIsSkipped()
                                )
                                .options(
                                        optionResponses
                                )
                                .build();
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        // =====================================================
        // BUILD FINAL RESULT
        // =====================================================

        return AttemptResultResponse
                .builder()
                .attemptId(attempt.getId())
                .quizId(
                        attempt.getQuiz().getId()
                )
                .quizTitle(
                        attempt.getQuiz().getTitle()
                )
                .score(
                        attempt.getScore()
                )
                .correctCount(
                        attempt.getCorrectCount()
                )
                .wrongCount(
                        attempt.getWrongCount()
                )
                .skippedCount(
                        attempt.getSkippedCount()
                )
                .percentage(
                        attempt.getPercentage()
                )
                .timeTakenSeconds(
                        attempt.getTimeTakenSeconds()
                )
                .rankAtTime(
                        attempt.getRankAtTime()
                )
                .status(
                        attempt.getStatus()
                )
                .submittedAt(
                        attempt.getSubmittedAt()
                )
                .answerReviews(
                        reviews
                )
                .build();
    }

    // =========================================================
    // BUILD HISTORY RESPONSE
    // =========================================================

    private RecentAttemptResponse buildRecentResponse(
            QuizAttempt attempt
    ) {

        return RecentAttemptResponse
                .builder()
                .attemptId(
                        attempt.getId()
                )
                .quizId(
                        attempt.getQuiz().getId()
                )
                .quizTitle(
                        attempt.getQuiz().getTitle()
                )
                .score(
                        attempt.getScore()
                )
                .percentage(
                        attempt.getPercentage()
                )
                .status(
                        attempt.getStatus()
                )
                .submittedAt(
                        attempt.getSubmittedAt()
                )
                .startedAt(
                        attempt.getStartedAt()
                )
                .build();
    }

    // =========================================================
    // CALCULATE RANK
    // =========================================================

    private int calculateRank(
            Long quizId,
            Double score
    ) {

        if (score == null) {
            return 1;
        }

        List<QuizAttempt> allAttempts =
                attemptRepository
                        .findByQuizIdOrderByScore(
                                quizId,
                                PageRequest.of(0, 1000)
                        );

        int rank = 1;

        for (QuizAttempt existingAttempt
                : allAttempts) {

            if (existingAttempt == null) {
                continue;
            }

            if (existingAttempt.getScore() == null) {
                continue;
            }

            // Higher score = better rank
            if (existingAttempt.getScore() > score) {
                rank++;
            }
        }

        return rank;
    }
}