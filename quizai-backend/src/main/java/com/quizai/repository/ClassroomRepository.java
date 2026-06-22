package com.quizai.repository;

import com.quizai.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    List<Classroom> findByTeacherIdAndIsActiveTrue(Long teacherId);

    Optional<Classroom> findByJoinCodeAndIsActiveTrue(String joinCode);

    boolean existsByJoinCode(String joinCode);
}