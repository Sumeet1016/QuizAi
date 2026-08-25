package com.quizai.repository;

import com.quizai.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {
    
    // ─── BASIC QUERIES ──────────────────────────────────────────────────────
    
    List<UserAnswer> findByAttemptId(Long attemptId);
    
    @Query("SELECT ua FROM UserAnswer ua WHERE ua.attempt.user.id = :userId")
    List<UserAnswer> findByUserId(@Param("userId") Long userId);
    
    List<UserAnswer> findByQuestionId(Long questionId);
    
    // ─── PERFORMANCE QUERIES ──────────────────────────────────────────────
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.attempt.user.id = :userId AND ua.isCorrect = true")
    Long countCorrectAnswersByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.attempt.user.id = :userId AND ua.isCorrect = false AND ua.isSkipped = false")
    Long countWrongAnswersByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.attempt.user.id = :userId AND ua.isSkipped = true")
    Long countSkippedAnswersByUserId(@Param("userId") Long userId);
    
    // ⭐ CHAPTER PERFORMANCE - This is what you need!
    @Query("SELECT " +
           "c.name as chapterName, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount, " +
           "COUNT(ua) as totalAttempts " +
           "FROM UserAnswer ua " +
           "JOIN ua.question q " +
           "JOIN q.chapter c " +
           "WHERE ua.attempt.user.id = :userId " +
           "GROUP BY c.id, c.name " +
           "ORDER BY (COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua)) ASC")
    List<Object[]> findChapterPerformanceByUserId(@Param("userId") Long userId);
    
    // ⭐ TOPIC PERFORMANCE (if you have topic_tag on Question)
    @Query("SELECT " +
           "q.topicTag as topic, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount, " +
           "COUNT(ua) as totalAttempts " +
           "FROM UserAnswer ua " +
           "JOIN ua.question q " +
           "WHERE ua.attempt.user.id = :userId " +
           "AND q.topicTag IS NOT NULL " +
           "GROUP BY q.topicTag " +
           "ORDER BY (COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua)) ASC")
    List<Object[]> findTopicPerformanceByUserId(@Param("userId") Long userId);
    
    // ─── SUBJECT PERFORMANCE ──────────────────────────────────────────────
    
    @Query("SELECT " +
           "s.name as subjectName, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount, " +
           "COUNT(ua) as totalAttempts " +
           "FROM UserAnswer ua " +
           "JOIN ua.question q " +
           "JOIN q.chapter c " +
           "JOIN c.subject s " +
           "WHERE ua.attempt.user.id = :userId " +
           "GROUP BY s.id, s.name " +
           "ORDER BY (COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua)) ASC")
    List<Object[]> findSubjectPerformanceByUserId(@Param("userId") Long userId);
    
    // ─── DIFFICULTY PERFORMANCE ───────────────────────────────────────────
    
    @Query("SELECT " +
           "q.difficulty as difficulty, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount, " +
           "COUNT(ua) as totalAttempts " +
           "FROM UserAnswer ua " +
           "JOIN ua.question q " +
           "WHERE ua.attempt.user.id = :userId " +
           "GROUP BY q.difficulty " +
           "ORDER BY (COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua)) ASC")
    List<Object[]> findDifficultyPerformanceByUserId(@Param("userId") Long userId);
    
    // ─── WEAK QUESTIONS (Questions user frequently gets wrong) ─────────────
    
    @Query("SELECT " +
           "q.id, " +
           "q.content, " +
           "COUNT(ua) as attemptCount, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount " +
           "FROM UserAnswer ua " +
           "JOIN ua.question q " +
           "WHERE ua.attempt.user.id = :userId " +
           "GROUP BY q.id, q.content " +
           "HAVING COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua) < 0.5 " +
           "ORDER BY (COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) * 1.0 / COUNT(ua)) ASC " +
           "LIMIT 10")
    List<Object[]> findWeakQuestionsByUserId(@Param("userId") Long userId);
    
    // ─── RECENT PERFORMANCE TREND ─────────────────────────────────────────
    
    @Query("SELECT " +
           "DATE(ua.attempt.submittedAt) as date, " +
           "COUNT(CASE WHEN ua.isCorrect = true THEN 1 END) as correctCount, " +
           "COUNT(ua) as totalAttempts " +
           "FROM UserAnswer ua " +
           "WHERE ua.attempt.user.id = :userId " +
           "AND ua.attempt.status = 'COMPLETED' " +
           "AND ua.attempt.submittedAt IS NOT NULL " +
           "GROUP BY DATE(ua.attempt.submittedAt) " +
           "ORDER BY DATE(ua.attempt.submittedAt) DESC " +
           "LIMIT 30")
    List<Object[]> findDailyPerformanceByUserId(@Param("userId") Long userId);
}