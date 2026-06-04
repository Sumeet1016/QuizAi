package com.quizai.repository;

import com.quizai.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findBySubjectIdAndIsActiveTrueOrderByOrderIndex(Long subjectId);

    List<Chapter> findByIsActiveTrue();

    List<Chapter> findBySubjectId(Long subjectId);

    int countBySubjectId(Long subjectId);

}