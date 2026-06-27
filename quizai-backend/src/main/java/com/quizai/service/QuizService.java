package com.quizai.service;

import com.quizai.dto.request.CreateQuizRequest;
import com.quizai.dto.response.*;
import com.quizai.entity.*;
import com.quizai.entity.enums.QuizType;
import com.quizai.entity.enums.Role;
import com.quizai.exception.BadRequestException;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;
    private final StudentClassroomRepository studentClassroomRepository;
    private final TestAssignmentRepository testAssignmentRepository;
    private final QuizAttemptRepository attemptRepository;

    // ── List quizzes with filters + pagination ────────────────────────────
    @Transactional(readOnly = true)
    public PageResponse<QuizResponse> getQuizzes(Long subjectId, String type,
            String search, int page, int size, Long userId) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        final QuizType quizType = (type != null && !type.isBlank())
                ? parseQuizType(type)
                : null;

        String searchTerm = (search == null) ? "" : search;

        Page<Quiz> quizPage;

        User user = userRepository.findById(userId).orElse(null);

        if (user != null && user.getRole() == Role.STUDENT) {
            // Students: only see quizzes assigned to their classrooms + quizzes they've
            // attempted
            Set<Long> visibleQuizIds = getVisibleQuizIdsForStudent(userId);

            if (visibleQuizIds.isEmpty()) {
                quizPage = Page.empty(pageable);
            } else {
                quizPage = quizRepository.findByIdInAndFilters(
                        visibleQuizIds, subjectId, quizType, searchTerm, pageable);
            }
        } else {
            // Teachers & Admins: see all quizzes
            quizPage = quizRepository.findFilteredQuizzes(
                    subjectId, quizType, searchTerm, pageable);
        }

        return PageResponse.<QuizResponse>builder()
                .content(quizPage.getContent().stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()))
                .page(quizPage.getNumber())
                .size(quizPage.getSize())
                .totalElements(quizPage.getTotalElements())
                .totalPages(quizPage.getTotalPages())
                .last(quizPage.isLast())
                .build();
    }

    private Set<Long> getVisibleQuizIdsForStudent(Long userId) {
        Set<Long> visibleIds = new HashSet<>();

        // 1. Quizzes assigned to student's classrooms
        List<StudentClassroom> enrollments = studentClassroomRepository.findByStudentId(userId);
        List<Long> classroomIds = enrollments.stream()
                .map(sc -> sc.getClassroom().getId())
                .collect(Collectors.toList());

        if (!classroomIds.isEmpty()) {
            List<TestAssignment> assignments = testAssignmentRepository
                    .findByClassroomIdInAndIsActiveTrue(classroomIds);
            assignments.forEach(ta -> visibleIds.add(ta.getQuiz().getId()));
        }

        // 2. Quizzes the student has already attempted
        List<QuizAttempt> attempts = attemptRepository.findByUser_Id(userId);
        attempts.forEach(a -> {
            if (a.getQuiz() != null) {
                visibleIds.add(a.getQuiz().getId());
            }
        });

        return visibleIds;
    }

    private QuizType parseQuizType(String type) {
        try {
            return QuizType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid quiz type: " + type);
        }
    }

    // ── Get single quiz by ID ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public QuizResponse getById(Long id) {
        Quiz quiz = findPublishedOrThrow(id);
        return toResponse(quiz);
    }

    // ── Create quiz ───────────────────────────────────────────────────────
    @CacheEvict(value = "quizList", allEntries = true)
    public QuizResponse create(CreateQuizRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Quiz quiz = Quiz.builder()
                .title(request.getTitle())
                .quizType(request.getQuizType())
                .durationMinutes(request.getDurationMinutes())
                .negativeMarking(request.getNegativeMarking())
                .createdBy(user)
                .isPublished(Boolean.TRUE.equals(request.getIsPublished()))
                .build();

        // Attach subject
        if (request.getSubjectId() != null) {
            quiz.setSubject(subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", request.getSubjectId())));
        }

        // Attach chapter
        if (request.getChapterId() != null) {
            quiz.setChapter(chapterRepository.findById(request.getChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Chapter", request.getChapterId())));
        }

        // Validate and attach questions
        List<Question> questions = questionRepository.findAllById(request.getQuestionIds());
        if (questions.size() != request.getQuestionIds().size()) {
            throw new BadRequestException("One or more question IDs are invalid");
        }

        quiz.setQuestions(questions);
        quiz.setTotalQuestions(questions.size());
        quiz.setTotalMarks(questions.size() * 4);

        Quiz saved = quizRepository.save(quiz);
        log.info("Quiz created: '{}' by user {}", quiz.getTitle(), userId);
        return toResponse(saved);
    }

    // ── Publish / Unpublish ───────────────────────────────────────────────
    @CacheEvict(value = "quizList", allEntries = true)
    public QuizResponse togglePublish(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", id));
        quiz.setIsPublished(!Boolean.TRUE.equals(quiz.getIsPublished()));
        return toResponse(quizRepository.save(quiz));
    }

    // ── Delete quiz ───────────────────────────────────────────────────────
    @CacheEvict(value = "quizList", allEntries = true)
    public void delete(Long id) {
        if (!quizRepository.existsById(id))
            throw new ResourceNotFoundException("Quiz", id);
        quizRepository.deleteById(id);
        log.info("Quiz deleted: {}", id);
    }

    // ── Mock tests ────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<QuizResponse> getMockTests() {
        return quizRepository.findByQuizTypeAndIsPublishedTrue(QuizType.MOCK)
                .stream()
                .limit(20)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private Quiz findPublishedOrThrow(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", id));
        if (!Boolean.TRUE.equals(quiz.getIsPublished()))
            throw new ResourceNotFoundException("Quiz", id);
        return quiz;
    }

    public QuizResponse toResponse(Quiz q) {
        return QuizResponse.builder()
                .id(q.getId())
                .title(q.getTitle())
                .quizType(q.getQuizType())
                .subjectId(q.getSubject() != null ? q.getSubject().getId() : null)
                .subjectName(q.getSubject() != null ? q.getSubject().getName() : null)
                .chapterId(q.getChapter() != null ? q.getChapter().getId() : null)
                .chapterName(q.getChapter() != null ? q.getChapter().getName() : null)
                .durationMinutes(q.getDurationMinutes())
                .totalQuestions(q.getTotalQuestions() != null ? q.getTotalQuestions() : 0)
                .totalMarks(q.getTotalMarks() != null ? q.getTotalMarks() : 0)
                .negativeMarking(q.getNegativeMarking())
                .isPublished(q.getIsPublished())
                .createdAt(q.getCreatedAt())
                .questions(null)
                .build();
    }
}