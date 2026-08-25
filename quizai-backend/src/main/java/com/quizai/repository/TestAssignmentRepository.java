package com.quizai.repository;

import com.quizai.entity.TestAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestAssignmentRepository extends JpaRepository<TestAssignment, Long> {
    List<TestAssignment> findByClassroomIdAndIsActiveTrue(Long classroomId);

    List<TestAssignment> findByQuizIdAndIsActiveTrue(Long quizId); 
    List<TestAssignment> findByAssignedByIdAndIsActiveTrue(Long teacherId);
    
    List<TestAssignment> findByClassroomIdInAndIsActiveTrue(List<Long> classroomIds);
    

}