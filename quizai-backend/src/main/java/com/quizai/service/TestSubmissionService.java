package com.quizai.service;

import com.quizai.entity.*;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TestSubmissionService {

    private final TestSubmissionRepository testSubmissionRepository;
    private final TestAssignmentRepository testAssignmentRepository;
    private final StudentClassroomRepository studentClassroomRepository;
    private final UserRepository userRepository;
    private final QuizRepository quizRepository;

    /**
     * Called when a student submits a quiz attempt.
     * If this quiz was assigned via a TestAssignment to any classroom the student
     * belongs to,
     * it creates/updates the TestSubmission so the teacher can track it.
     */
    public void recordSubmission(Long quizId, Long studentId, Long attemptId, Double score, Double percentage) {
        User student = userRepository.findById(studentId).orElse(null);
        if (student == null)
            return;

        // Find all active test assignments for this quiz
        List<TestAssignment> assignments = testAssignmentRepository.findByQuizIdAndIsActiveTrue(quizId);

        for (TestAssignment assignment : assignments) {
            Long classroomId = assignment.getClassroom().getId();

            // Check if student is enrolled in this classroom
            boolean isEnrolled = studentClassroomRepository
                    .existsByStudentIdAndClassroomId(studentId, classroomId);

            if (isEnrolled) {
                // Find existing submission or create new
                TestSubmission submission = testSubmissionRepository
                        .findByTestAssignmentIdAndStudentId(assignment.getId(), studentId)
                        .orElse(TestSubmission.builder()
                                .testAssignment(assignment)
                                .student(student)
                                .build());

                submission.setAttemptId(attemptId);
                submission.setIsSubmitted(true);
                submission.setSubmittedAt(LocalDateTime.now());
                submission.setScore(score);
                submission.setPercentage(percentage);

                testSubmissionRepository.save(submission);
            }
        }
    }
}