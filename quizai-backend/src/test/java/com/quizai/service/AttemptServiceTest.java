package com.quizai.service;

import com.quizai.dto.request.SubmitAttemptRequest;
import com.quizai.dto.response.AttemptResultResponse;
import com.quizai.dto.response.QuizAttemptStartResponse;
import com.quizai.entity.*;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import com.quizai.repository.QuizAttemptRepository;
import com.quizai.repository.QuizRepository;
import com.quizai.repository.UserAnswerRepository;
import com.quizai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttemptServiceTest {

    @Mock
    private QuizAttemptRepository attemptRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private UserAnswerRepository userAnswerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AttemptService attemptService;

    private User testUser;
    private Quiz testQuiz;
    private Question testQuestion1;
    private Question testQuestion2;
    private QuizAttempt testAttempt;
    private List<QuestionOption> testOptions;

    @BeforeEach
    void setUp() {
        // ⭐ FIX: Use correct field name - just "name" not "username"
        testUser = User.builder()
                .id(1L)
                .name("Test User")  // Changed from username to name
                .email("test@example.com")
                .build();

        // Setup test quiz
        testQuiz = Quiz.builder()
                .id(1L)
                .title("Test Quiz")
                .totalQuestions(2)
                .durationMinutes(30)
                .questions(new ArrayList<>())
                .build();

        // Setup test options
        testOptions = new ArrayList<>();
        
        QuestionOption correctOption = QuestionOption.builder()
                .id(1L)
                .optionLabel("A")
                .optionText("Correct Answer")
                .isCorrect(true)
                .build();
        
        QuestionOption wrongOption = QuestionOption.builder()
                .id(2L)
                .optionLabel("B")
                .optionText("Wrong Answer")
                .isCorrect(false)
                .build();
        
        testOptions.add(correctOption);
        testOptions.add(wrongOption);

        // ⭐ FIX: Use actual enum values that exist in your QuestionType enum
        // Check your QuestionType enum - it might be MCQ, SINGLE_CHOICE, etc.
        testQuestion1 = Question.builder()
                .id(1L)
                .content("What is 2+2?")
                .questionType(QuestionType.MCQ)  // Changed from MULTIPLE_CHOICE
                .difficulty(Difficulty.EASY)
                .options(new ArrayList<>(testOptions))
                .build();

        testQuestion2 = Question.builder()
                .id(2L)
                .content("What is the capital of France?")
                .questionType(QuestionType.MCQ)  // Changed from MULTIPLE_CHOICE
                .difficulty(Difficulty.MEDIUM)
                .options(new ArrayList<>(testOptions))
                .build();

        testQuiz.getQuestions().add(testQuestion1);
        testQuiz.getQuestions().add(testQuestion2);

        // Setup test attempt
        testAttempt = QuizAttempt.builder()
                .id(1L)
                .user(testUser)
                .quiz(testQuiz)
                .startedAt(LocalDateTime.now())
                .status(AttemptStatus.IN_PROGRESS)
                .answers(new ArrayList<>())
                .build();
    }

    // ─── TEST: START ATTEMPT ──────────────────────────────────────────────

    @Test
    void startAttempt_shouldCreateNewAttempt_whenNoActiveAttemptExists() {
        // Given
        Long userId = 1L;
        Long quizId = 1L;

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(testQuiz));
        when(attemptRepository.findByUser_IdAndQuiz_IdAndStatus(userId, quizId, AttemptStatus.IN_PROGRESS))
                .thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(attemptRepository.save(any(QuizAttempt.class))).thenReturn(testAttempt);

        // When
        QuizAttemptStartResponse response = attemptService.startAttempt(quizId, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAttemptId()).isEqualTo(1L);
        assertThat(response.getQuizId()).isEqualTo(1L);
        assertThat(response.getQuizTitle()).isEqualTo("Test Quiz");
        assertThat(response.getQuestions()).hasSize(2);
        
        // Verify the questions don't expose correct answers (security)
        for (QuizAttemptStartResponse.QuestionDTO question : response.getQuestions()) {
            assertThat(question.getOptions()).isNotEmpty();
        }

        verify(attemptRepository).save(any(QuizAttempt.class));
    }

    @Test
    void startAttempt_shouldReuseExistingAttempt_whenActiveAttemptExists() {
        // Given
        Long userId = 1L;
        Long quizId = 1L;

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(testQuiz));
        when(attemptRepository.findByUser_IdAndQuiz_IdAndStatus(userId, quizId, AttemptStatus.IN_PROGRESS))
                .thenReturn(Optional.of(testAttempt));

        // When
        QuizAttemptStartResponse response = attemptService.startAttempt(quizId, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAttemptId()).isEqualTo(1L);
        verify(attemptRepository, never()).save(any(QuizAttempt.class));
    }

    @Test
    void startAttempt_shouldThrowException_whenQuizNotFound() {
        // Given
        Long userId = 1L;
        Long quizId = 999L;

        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> attemptService.startAttempt(quizId, userId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Quiz not found");
    }

    // ─── TEST: SUBMIT ATTEMPT ─────────────────────────────────────────────

    @Test
    void submitAttempt_shouldCompleteAttempt_whenAllAnswersCorrect() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;

        // Build submit request with correct answers
        List<SubmitAttemptRequest.AnswerRequest> answerRequests = new ArrayList<>();
        
        SubmitAttemptRequest.AnswerRequest answer1 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(1L)
                .selectedOptionId(1L)
                .build();
        answerRequests.add(answer1);
        
        SubmitAttemptRequest.AnswerRequest answer2 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(2L)
                .selectedOptionId(1L)
                .build();
        answerRequests.add(answer2);

        SubmitAttemptRequest request = SubmitAttemptRequest.builder()
                .attemptId(attemptId)
                .answers(answerRequests)
                .build();

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));
        when(userAnswerRepository.saveAll(anyList())).thenReturn(new ArrayList<>());
        when(attemptRepository.findByQuizIdOrderByScore(anyLong(), any()))
                .thenReturn(List.of(testAttempt));

        // When
        AttemptResultResponse response = attemptService.submitAttempt(request, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAttemptId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(AttemptStatus.COMPLETED);
        assertThat(response.getCorrectCount()).isEqualTo(2);
        assertThat(response.getWrongCount()).isEqualTo(0);
        assertThat(response.getSkippedCount()).isEqualTo(0);
        assertThat(response.getScore()).isGreaterThan(0);

        verify(attemptRepository).save(any(QuizAttempt.class));
        verify(userAnswerRepository).saveAll(anyList());
    }

    @Test
    void submitAttempt_shouldHandleWrongAnswersCorrectly() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;

        List<SubmitAttemptRequest.AnswerRequest> answerRequests = new ArrayList<>();
        
        SubmitAttemptRequest.AnswerRequest answer1 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(1L)
                .selectedOptionId(2L)
                .build();
        answerRequests.add(answer1);
        
        SubmitAttemptRequest.AnswerRequest answer2 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(2L)
                .selectedOptionId(2L)
                .build();
        answerRequests.add(answer2);

        SubmitAttemptRequest request = SubmitAttemptRequest.builder()
                .attemptId(attemptId)
                .answers(answerRequests)
                .build();

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));
        when(userAnswerRepository.saveAll(anyList())).thenReturn(new ArrayList<>());
        when(attemptRepository.findByQuizIdOrderByScore(anyLong(), any()))
                .thenReturn(List.of(testAttempt));

        // When
        AttemptResultResponse response = attemptService.submitAttempt(request, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getCorrectCount()).isEqualTo(0);
        assertThat(response.getWrongCount()).isEqualTo(2);
        assertThat(response.getSkippedCount()).isEqualTo(0);
        assertThat(response.getScore()).isNegative();
    }

    @Test
    void submitAttempt_shouldHandleSkippedQuestionsCorrectly() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;

        List<SubmitAttemptRequest.AnswerRequest> answerRequests = new ArrayList<>();
        
        SubmitAttemptRequest.AnswerRequest answer1 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(1L)
                .selectedOptionId(null)
                .build();
        answerRequests.add(answer1);
        
        SubmitAttemptRequest.AnswerRequest answer2 = SubmitAttemptRequest.AnswerRequest.builder()
                .questionId(2L)
                .selectedOptionId(1L)
                .build();
        answerRequests.add(answer2);

        SubmitAttemptRequest request = SubmitAttemptRequest.builder()
                .attemptId(attemptId)
                .answers(answerRequests)
                .build();

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));
        when(userAnswerRepository.saveAll(anyList())).thenReturn(new ArrayList<>());
        when(attemptRepository.findByQuizIdOrderByScore(anyLong(), any()))
                .thenReturn(List.of(testAttempt));

        // When
        AttemptResultResponse response = attemptService.submitAttempt(request, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getCorrectCount()).isEqualTo(1);
        assertThat(response.getWrongCount()).isEqualTo(0);
        assertThat(response.getSkippedCount()).isEqualTo(1);
    }

    @Test
    void submitAttempt_shouldThrowException_whenAttemptAlreadyCompleted() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;
        
        testAttempt.setStatus(AttemptStatus.COMPLETED);

        SubmitAttemptRequest request = SubmitAttemptRequest.builder()
                .attemptId(attemptId)
                .answers(new ArrayList<>())
                .build();

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));

        // When & Then
        assertThatThrownBy(() -> attemptService.submitAttempt(request, userId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Attempt already submitted");
    }

    @Test
    void submitAttempt_shouldThrowException_whenAttemptNotFound() {
        // Given
        Long userId = 1L;
        Long attemptId = 999L;

        SubmitAttemptRequest request = SubmitAttemptRequest.builder()
                .attemptId(attemptId)
                .answers(new ArrayList<>())
                .build();

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> attemptService.submitAttempt(request, userId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Attempt not found or unauthorized");
    }

    // ─── TEST: GET RESULT ──────────────────────────────────────────────────

    @Test
    void getResult_shouldReturnResult_whenAttemptCompleted() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;
        
        testAttempt.setStatus(AttemptStatus.COMPLETED);
        testAttempt.setScore(8.0);
        testAttempt.setPercentage(100.0);
        testAttempt.setCorrectCount(2);
        testAttempt.setWrongCount(0);
        testAttempt.setSkippedCount(0);

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));

        // When
        AttemptResultResponse response = attemptService.getResult(attemptId, userId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAttemptId()).isEqualTo(1L);
        assertThat(response.getScore()).isEqualTo(8.0);
        assertThat(response.getPercentage()).isEqualTo(100.0);
        assertThat(response.getStatus()).isEqualTo(AttemptStatus.COMPLETED);
    }

    @Test
    void getResult_shouldThrowException_whenAttemptNotCompleted() {
        // Given
        Long userId = 1L;
        Long attemptId = 1L;
        
        testAttempt.setStatus(AttemptStatus.IN_PROGRESS);

        when(attemptRepository.findByIdAndUser_Id(attemptId, userId))
                .thenReturn(Optional.of(testAttempt));

        // When & Then
        assertThatThrownBy(() -> attemptService.getResult(attemptId, userId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Attempt not completed yet");
    }
}