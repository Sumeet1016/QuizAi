package com.quizai.repository;

import com.quizai.entity.Quiz;
import com.quizai.entity.enums.QuizType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    Page<Quiz> findByIsPublishedTrue(Pageable pageable);

    Page<Quiz> findBySubjectIdAndIsPublishedTrue(Long subjectId, Pageable pageable);

    Page<Quiz> findByChapterIdAndIsPublishedTrue(Long chapterId, Pageable pageable);

    List<Quiz> findByQuizTypeAndIsPublishedTrue(QuizType quizType);

    @Query("SELECT q FROM Quiz q WHERE q.isPublished = true AND " +
           "(LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Quiz> searchQuizzes(String search, Pageable pageable);

    @Query("""
                SELECT q FROM Quiz q
                WHERE (:subjectId IS NULL OR q.subject.id = :subjectId)
                  AND (:quizType IS NULL OR q.quizType = :quizType)
                  AND (
                        :search = '' OR
                        LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%'))
                      )
            """)
    Page<Quiz> findFilteredQuizzes(Long subjectId,
            QuizType quizType,
            String search,
            Pageable pageable);
            
    long countByIsPublished(boolean published);
}
