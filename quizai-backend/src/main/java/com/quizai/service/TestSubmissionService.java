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

        List<TestAssignment> assignments = testAssignmentRepository.findByQuizIdAndIsActiveTrue(quizId);

        for (TestAssignment assignment : assignments) {
            Long classroomId = assignment.getClassroom().getId();

            boolean isEnrolled = studentClassroomRepository
                    .existsByStudentIdAndClassroomId(studentId, classroomId);

            if (isEnrolled) {
                TestSubmission submission = testSubmissionRepository
                        .findByTestAssignmentIdAndStudentId(assignment.getId(), studentId)
                        .orElse(null);

                if (submission != null) {
                    // Update ONLY if score is better or not set
                    if (submission.getScore() == null || score > submission.getScore()) {
                        submission.setAttemptId(attemptId);
                        submission.setIsSubmitted(true);
                        submission.setSubmittedAt(LocalDateTime.now());
                        submission.setScore(score);
                        submission.setPercentage(percentage);
                        testSubmissionRepository.save(submission);
                    }
                } else {
                    // Create only if doesn't exist
                    submission = TestSubmission.builder()
                            .testAssignment(assignment)
                            .student(student)
                            .attemptId(attemptId)
                            .isSubmitted(true)
                            .submittedAt(LocalDateTime.now())
                            .score(score)
                            .percentage(percentage)
                            .build();
                    testSubmissionRepository.save(submission);
                }
            }
        }
    }
}