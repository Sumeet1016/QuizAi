package com.quizai.repository;

import com.quizai.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByIsActiveTrue();

    @Query("SELECT DISTINCT s FROM Subject s LEFT JOIN FETCH s.chapters WHERE s.isActive = true")
    List<Subject> findActiveSubjectsWithChapters();
}