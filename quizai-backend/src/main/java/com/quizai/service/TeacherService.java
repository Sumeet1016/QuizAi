package com.quizai.service;

import com.quizai.dto.request.*;
import com.quizai.dto.response.*;
import com.quizai.entity.*;
import com.quizai.entity.enums.Role;
import com.quizai.exception.BadRequestException;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherService {

    private final ClassroomRepository classroomRepository;
    private final StudentClassroomRepository studentClassroomRepository;
    private final TestAssignmentRepository testAssignmentRepository;
    private final TestSubmissionRepository testSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;

    // ──── CLASSROOM ────────────────────────────────────────────────

    public ClassroomResponse createClassroom(User teacher, ClassroomRequest request) {
        String joinCode = generateUniqueJoinCode();
        Classroom classroom = Classroom.builder()
                .name(request.getName())
                .description(request.getDescription())
                .subject(request.getSubject())
                .joinCode(joinCode)
                .teacher(teacher)
                .build();
        classroom = classroomRepository.save(classroom);
        return mapToClassroomResponse(classroom);
    }

    public List<ClassroomResponse> getTeacherClassrooms(Long teacherId) {
        return classroomRepository.findByTeacherIdAndIsActiveTrue(teacherId)
                .stream().map(this::mapToClassroomResponse).collect(Collectors.toList());
    }

    public ClassroomResponse getClassroomDetail(Long classroomId) {
        Classroom c = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", classroomId));
        return mapToClassroomResponse(c);
    }

    public void deactivateClassroom(Long teacherId, Long classroomId) {
        Classroom c = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", classroomId));
        if (!c.getTeacher().getId().equals(teacherId)) {
            throw new BadRequestException("You can only manage your own classrooms");
        }
        c.setIsActive(false);
        classroomRepository.save(c);
    }

    // ──── STUDENT JOIN ─────────────────────────────────────────────

    public ClassroomResponse joinClassroom(User student, String joinCode) {
        if (!student.getRole().equals(Role.STUDENT)) {
            throw new BadRequestException("Only students can join classrooms");
        }
        Classroom classroom = classroomRepository.findByJoinCodeAndIsActiveTrue(joinCode)
                .orElseThrow(() -> new BadRequestException("Invalid or inactive join code"));

        if (studentClassroomRepository.existsByStudentIdAndClassroomId(student.getId(), classroom.getId())) {
            throw new BadRequestException("Already enrolled in this classroom");
        }

        StudentClassroom sc = StudentClassroom.builder()
                .student(student).classroom(classroom).build();
        studentClassroomRepository.save(sc);

        return mapToClassroomResponse(classroom);
    }

    public List<ClassroomResponse> getStudentClassrooms(Long studentId) {
        return studentClassroomRepository.findByStudentId(studentId)
                .stream().map(sc -> mapToClassroomResponse(sc.getClassroom()))
                .collect(Collectors.toList());
    }

    // ──── TEST ASSIGNMENT ──────────────────────────────────────────

    public TestAssignmentResponse assignTest(User teacher, TestAssignmentRequest request) {
        Classroom classroom = classroomRepository.findById(request.getClassroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", request.getClassroomId()));
        if (!classroom.getTeacher().getId().equals(teacher.getId())) {
            throw new BadRequestException("You can only assign tests to your classrooms");
        }
        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", request.getQuizId()));

        TestAssignment ta = TestAssignment.builder()
                .quiz(quiz).classroom(classroom).assignedBy(teacher)
                .dueDate(request.getDueDate()).build();
        ta = testAssignmentRepository.save(ta);
        return mapToTestAssignmentResponse(ta);
    }

    public List<TestAssignmentResponse> getClassroomTests(Long classroomId) {
        return testAssignmentRepository.findByClassroomIdAndIsActiveTrue(classroomId)
                .stream().map(this::mapToTestAssignmentResponse).collect(Collectors.toList());
    }

    public TestAssignmentResponse getTestSubmissionDetail(Long testAssignmentId) {
        TestAssignment ta = testAssignmentRepository.findById(testAssignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Test Assignment", testAssignmentId));
        return mapToTestAssignmentResponse(ta);
    }

    // ──── LEADERBOARD ──────────────────────────────────────────────

    public List<LeaderboardEntry> getClassroomLeaderboard(Long classroomId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", classroomId));
        List<StudentClassroom> enrollments = studentClassroomRepository.findByClassroomId(classroomId);

        return enrollments.stream().map(sc -> {
            User student = sc.getStudent();
            List<TestSubmission> subs = testSubmissionRepository.findByStudentId(student.getId());
            double avg = subs.stream()
                    .filter(s -> s.getPercentage() != null)
                    .mapToDouble(TestSubmission::getPercentage)
                    .average()
                    .orElse(0);
            return new LeaderboardEntry(student.getId(), student.getName(), avg);
        }).sorted((a, b) -> Double.compare(b.getScore(), a.getScore())).collect(Collectors.toList());
    }

    // ──── TEACHER QUESTIONS ────────────────────────────────────────

    public List<QuestionResponse> getTeacherQuestions(Long teacherId) {
        List<Question> questions = questionRepository.findByCreatedById(teacherId);
        return questions.stream()
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());
    }

    private QuestionResponse toQuestionResponse(Question q) {
        String chapterName = null;
        String subjectName = null;

        if (q.getChapter() != null) {
            chapterName = q.getChapter().getName();
            if (q.getChapter().getSubject() != null) {
                subjectName = q.getChapter().getSubject().getName();
            }
        }

        List<QuestionResponse.OptionResponse> options = q.getOptions().stream()
                .map(opt -> QuestionResponse.OptionResponse.builder()
                        .id(opt.getId())
                        .optionText(opt.getOptionText())
                        .optionLabel(opt.getOptionLabel())
                        .isCorrect(opt.getIsCorrect())
                        .build())
                .collect(Collectors.toList());

        return QuestionResponse.builder()
                .id(q.getId())
                .content(q.getContent())
                .questionType(q.getQuestionType())
                .difficulty(q.getDifficulty())
                .explanation(q.getExplanation())
                .topicTag(q.getTopicTag())
                .chapterName(chapterName)
                .subjectName(subjectName)
                .options(options)
                .build();
    }
    // ──── HELPERS ──────────────────────────────────────────────────

    private String generateUniqueJoinCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        String code;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(chars.charAt(random.nextInt(chars.length())));
            }
            code = sb.toString();
        } while (classroomRepository.existsByJoinCode(code));
        return code;
    }

    private ClassroomResponse mapToClassroomResponse(Classroom c) {
        List<StudentClassroom> enrollments = studentClassroomRepository.findByClassroomId(c.getId());
        List<ClassroomResponse.StudentInfo> students = enrollments.stream()
        
                .map(sc -> ClassroomResponse.StudentInfo.builder()
                        .id(sc.getStudent().getId())
                        .name(sc.getStudent().getName())
                        .email(sc.getStudent().getEmail())
                        .joinedAt(sc.getJoinedAt())
                        .build())
                .collect(Collectors.toList());
        List<TestAssignment> tests = testAssignmentRepository.findByClassroomIdAndIsActiveTrue(c.getId());
        long testCount = tests.size();
        return ClassroomResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .joinCode(c.getJoinCode())
                .subject(c.getSubject())
                .teacherName(c.getTeacher().getName())
                .teacherId(c.getTeacher().getId())
                .isActive(c.getIsActive())
                .createdAt(c.getCreatedAt())
                .studentCount((long) students.size())
                .students(students)
                .testCount(testCount)
                .build();
    }

    private TestAssignmentResponse mapToTestAssignmentResponse(TestAssignment ta) {
        List<StudentClassroom> enrollments = studentClassroomRepository.findByClassroomId(ta.getClassroom().getId());
        List<TestSubmission> subs = testSubmissionRepository.findByTestAssignmentId(ta.getId());

        List<TestAssignmentResponse.SubmissionInfo> subInfos = enrollments.stream().map(sc -> {
            User student = sc.getStudent();
            TestSubmission sub = subs.stream()
                    .filter(s -> s.getStudent().getId().equals(student.getId()))
                    .findFirst()
                    .orElse(null);
            return TestAssignmentResponse.SubmissionInfo.builder()
                    .studentId(student.getId())
                    .studentName(student.getName())
                    .isSubmitted(sub != null && sub.getIsSubmitted())
                    .submittedAt(sub != null ? sub.getSubmittedAt() : null)
                    .score(sub != null ? sub.getScore() : null)
                    .percentage(sub != null ? sub.getPercentage() : null)
                    .build();
        }).collect(Collectors.toList());

        long submitted = subInfos.stream().filter(TestAssignmentResponse.SubmissionInfo::getIsSubmitted).count();

        return TestAssignmentResponse.builder()
                .id(ta.getId())
                .quizId(ta.getQuiz().getId())
                .quizTitle(ta.getQuiz().getTitle())
                .classroomId(ta.getClassroom().getId())
                .classroomName(ta.getClassroom().getName())
                .dueDate(ta.getDueDate())
                .assignedAt(ta.getAssignedAt())
                .isActive(ta.getIsActive())
                .totalStudents((long) enrollments.size())
                .submittedCount(submitted)
                .submissions(subInfos)
                .build();
    }

    

    // ──── INNER CLASS ──────────────────────────────────────────────
    @Getter
    @AllArgsConstructor
    public static class LeaderboardEntry {
        private Long userId;
        private String name;
        private double score;
    }
}