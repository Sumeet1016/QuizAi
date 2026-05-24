package com.quizai.service;

import com.quizai.dto.request.SubmitAttemptRequest;
import com.quizai.dto.response.AttemptResultResponse;
import com.quizai.entity.*;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import com.quizai.entity.enums.Role;
import com.quizai.exception.BadRequestException;
import com.quizai.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttemptService Unit Tests")
class AttemptServiceTest {

    @Mock private QuizAttemptRepository attemptRepository;
    @Mock private QuizRepository quizRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private UserAnswerRepository answerRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;
    @Mock private EmailService emailService;

    @InjectMocks
    private AttemptService attemptService;

    private User testUser;
    private Quiz testQuiz;
    private Question testQuestion;
    private QuestionOption correctOption;
    private QuestionOption wrongOption;
    private QuizAttempt inProgressAttempt;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).name("Arjun").email("arjun@test.com")
            .role(Role.STUDENT).isVerified(true).build();

        correctOption = QuestionOption.builder().id(10L).optionText("Mitochondria")
            .optionLabel("B").isCorrect(true).build();
        wrongOption = QuestionOption.builder().id(11L).optionText("Nucleus")
            .optionLabel("A").isCorrect(false).build();

        testQuestion = Question.builder()
            .id(100L)
            .content("Which organelle synthesizes ATP?")
            .questionType(QuestionType.MCQ)
            .difficulty(Difficulty.MEDIUM)
            .options(List.of(wrongOption, correctOption))
            .build();

        // Wire back-references
        correctOption.setQuestion(testQuestion);
        wrongOption.setQuestion(testQuestion);

        testQuiz = Quiz.builder()
            .id(50L).title("Biology Mock").isPublished(true)
            .totalQuestions(1).totalMarks(4)
            .durationMinutes(60)
            .negativeMarking(1.0)
            .questions(new ArrayList<>(List.of(testQuestion)))
            .build();

        inProgressAttempt = QuizAttempt.builder()
            .id(200L).user(testUser).quiz(testQuiz)
            .startedAt(LocalDateTime.now().minusMinutes(10))
            .status(AttemptStatus.IN_PROGRESS)
            .answers(new ArrayList<>())
            .build();
    }

    // ── START ATTEMPT ─────────────────────────────────────────────────────

    @Test
    @DisplayName("startAttempt() - success: creates attempt and returns questions without answers")
    void startAttempt_success() {
        when(quizRepository.findById(50L)).thenReturn(Optional.of(testQuiz));
        when(attemptRepository.existsByUser_IdAndQuiz_IdAndStatus(1L, 50L,
            AttemptStatus.IN_PROGRESS)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(attemptRepository.save(any())).thenReturn(inProgressAttempt);

        var result = attemptService.startAttempt(50L, 1L);

        assertThat(result.getAttemptId()).isEqualTo(200L);
        assertThat(result.getQuizTitle()).isEqualTo("Biology Mock");
        assertThat(result.getTotalQuestions()).isEqualTo(1);
        // Verify options do NOT have isCorrect revealed
        result.getQuestions().forEach(q ->
            q.getOptions().forEach(opt ->
                assertThat(opt.isCorrect()).isFalse()));
    }

    @Test
    @DisplayName("startAttempt() - fails: quiz not published throws ResourceNotFoundException")
    void startAttempt_quizNotPublished_throwsException() {
        testQuiz.setIsPublished(false);
        when(quizRepository.findById(50L)).thenReturn(Optional.of(testQuiz));

        assertThatThrownBy(() -> attemptService.startAttempt(50L, 1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("not available");
    }

    @Test
    @DisplayName("startAttempt() - fails: duplicate in-progress attempt throws BadRequestException")
    void startAttempt_duplicateAttempt_throwsBadRequest() {
        when(quizRepository.findById(50L)).thenReturn(Optional.of(testQuiz));
        when(attemptRepository.existsByUser_IdAndQuiz_IdAndStatus(1L, 50L,
            AttemptStatus.IN_PROGRESS))
            .thenReturn(true);

        assertThatThrownBy(() -> attemptService.startAttempt(50L, 1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("in-progress");
    }

    // ── SUBMIT ATTEMPT ────────────────────────────────────────────────────

    @Test
    @DisplayName("submitAttempt() - correct answer: score = +4, percentage = 100%")
    void submitAttempt_correctAnswer_fullScore() {
        SubmitAttemptRequest.AnswerItem entry = new SubmitAttemptRequest.AnswerItem();
        entry.setQuestionId(100L);
        entry.setSelectedOptionId(10L); // correct option ID
        entry.setTimeSpentSeconds(30);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(200L);
        request.setAnswers(List.of(entry));

        when(attemptRepository.findByIdAndUser_Id(200L, 1L))
            .thenReturn(Optional.of(inProgressAttempt));
        when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
        when(attemptRepository.findAll()).thenReturn(List.of());
        when(attemptRepository.save(any())).thenReturn(inProgressAttempt);
        doNothing().when(notificationService).createNotification(any(), any(), any(), any());

        AttemptResultResponse result = attemptService.submitAttempt(request, 1L);

        assertThat(result.getScore()).isEqualTo(4.0);
        assertThat(result.getCorrectCount()).isEqualTo(1);
        assertThat(result.getWrongCount()).isEqualTo(0);
        assertThat(result.getPercentage()).isEqualTo(100.0);
        assertThat(result.getRankAtTime()).isEqualTo(1);
    }

    @Test
    @DisplayName("submitAttempt() - wrong answer: score = -1 (negative marking)")
    void submitAttempt_wrongAnswer_negativeScore() {
        SubmitAttemptRequest.AnswerItem entry = new SubmitAttemptRequest.AnswerItem();
        entry.setQuestionId(100L);
        entry.setSelectedOptionId(11L); // wrong option ID
        entry.setTimeSpentSeconds(20);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(200L);
        request.setAnswers(List.of(entry));

        when(attemptRepository.findByIdAndUser_Id(200L, 1L))
            .thenReturn(Optional.of(inProgressAttempt));
        when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
        when(attemptRepository.findAll()).thenReturn(List.of(
            QuizAttempt.builder().id(201L).quiz(testQuiz).status(AttemptStatus.COMPLETED).score(4.0).build(),
            QuizAttempt.builder().id(202L).quiz(testQuiz).status(AttemptStatus.COMPLETED).score(1.0).build()
        ));
        when(attemptRepository.save(any())).thenReturn(inProgressAttempt);
        doNothing().when(notificationService).createNotification(any(), any(), any(), any());

        AttemptResultResponse result = attemptService.submitAttempt(request, 1L);

        assertThat(result.getScore()).isEqualTo(-1.0);
        assertThat(result.getCorrectCount()).isEqualTo(0);
        assertThat(result.getWrongCount()).isEqualTo(1);
        assertThat(result.getRankAtTime()).isEqualTo(3);
    }

    @Test
    @DisplayName("submitAttempt() - skipped answer: score = 0, no negative marking")
    void submitAttempt_skippedAnswer_zeroScore() {
        SubmitAttemptRequest.AnswerItem entry = new SubmitAttemptRequest.AnswerItem();
        entry.setQuestionId(100L);
        entry.setSelectedOptionId(null); // skipped
        entry.setTimeSpentSeconds(0);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(200L);
        request.setAnswers(List.of(entry));

        when(attemptRepository.findByIdAndUser_Id(200L, 1L))
            .thenReturn(Optional.of(inProgressAttempt));
        when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
        when(attemptRepository.findAll()).thenReturn(List.of(
            QuizAttempt.builder().id(201L).quiz(testQuiz).status(AttemptStatus.COMPLETED).score(4.0).build(),
            QuizAttempt.builder().id(202L).quiz(testQuiz).status(AttemptStatus.COMPLETED).score(1.0).build()
        ));
        when(attemptRepository.save(any())).thenReturn(inProgressAttempt);
        doNothing().when(notificationService).createNotification(any(), any(), any(), any());

        AttemptResultResponse result = attemptService.submitAttempt(request, 1L);

        assertThat(result.getScore()).isEqualTo(0.0);
        assertThat(result.getSkippedCount()).isEqualTo(1);
        assertThat(result.getWrongCount()).isEqualTo(0);
        assertThat(result.getRankAtTime()).isEqualTo(3);
    }

    @Test
    @DisplayName("submitAttempt() - already completed attempt throws BadRequestException")
    void submitAttempt_alreadyCompleted_throwsBadRequest() {
        inProgressAttempt.setStatus(AttemptStatus.COMPLETED);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(200L);
        request.setAnswers(List.of());

        when(attemptRepository.findByIdAndUser_Id(200L, 1L))
            .thenReturn(Optional.of(inProgressAttempt));

        assertThatThrownBy(() -> attemptService.submitAttempt(request, 1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("already been submitted");
    }
}
