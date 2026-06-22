package com.quizai.repository;

import com.quizai.entity.StudentClassroom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentClassroomRepository extends JpaRepository<StudentClassroom, Long> {
    List<StudentClassroom> findByStudentId(Long studentId);

    List<StudentClassroom> findByClassroomId(Long classroomId);

    Optional<StudentClassroom> findByStudentIdAndClassroomId(Long studentId, Long classroomId);

    boolean existsByStudentIdAndClassroomId(Long studentId, Long classroomId);
}