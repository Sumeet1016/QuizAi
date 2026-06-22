package com.quizai.repository;

import com.quizai.entity.Question;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    Page<Question> findByChapterId(Long chapterId, Pageable pageable);

    Page<Question> findByDifficulty(Difficulty difficulty, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.chapter.id = :chapterId " +
            "AND q.difficulty = :difficulty AND q.questionType = :type")
    List<Question> findByChapterAndDifficultyAndType(
            Long chapterId, Difficulty difficulty, QuestionType type, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.chapter.subject.id = :subjectId ORDER BY RAND()")
    List<Question> findRandomBySubjectId(Long subjectId, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.chapter.id = :chapterId ORDER BY RAND()")
    List<Question> findRandomByChapterId(Long chapterId, Pageable pageable);

    @Query("""
            SELECT q FROM Question q
            WHERE (:subjectId IS NULL OR q.chapter.subject.id = :subjectId)
            AND (:chapterId IS NULL OR q.chapter.id = :chapterId)
            AND (:difficulty IS NULL OR q.difficulty = :difficulty)
            AND (:type IS NULL OR q.questionType = :type)
            AND (:topic IS NULL OR LOWER(q.topicTag) LIKE LOWER(CONCAT('%', :topic, '%')))
            """)
    Page<Question> filterQuestions(
            Long subjectId,
            Long chapterId,
            Difficulty difficulty,
            QuestionType type,
            String topic,
            Pageable pageable);

    long countByChapterId(Long chapterId);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.chapter.subject.id = :subjectId")
    long countByChapterSubjectId(@Param("subjectId") Long subjectId);

    long countByIsAiGenerated(boolean aiGenerated);
    
    List<Question> findByCreatedById(Long userId);

}