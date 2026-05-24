package com.quizai.repository;

import com.quizai.dto.response.SubjectResponse;
import com.quizai.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findBySubjectIdAndIsActiveTrueOrderByOrderIndex(Long subjectId);
        long countBySubjectId(Long subjectId);
    // Collection<SubjectResponse> findBySubjectIdAndActiveTrueOrderByOrderIndex(Long subjectId);
}
