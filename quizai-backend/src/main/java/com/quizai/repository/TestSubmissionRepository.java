package com.quizai.repository;

import com.quizai.entity.TestSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TestSubmissionRepository extends JpaRepository<TestSubmission, Long> {
    List<TestSubmission> findByTestAssignmentId(Long testAssignmentId);

    Optional<TestSubmission> findByTestAssignmentIdAndStudentId(Long testAssignmentId, Long studentId);

    List<TestSubmission> findByStudentId(Long studentId);
}