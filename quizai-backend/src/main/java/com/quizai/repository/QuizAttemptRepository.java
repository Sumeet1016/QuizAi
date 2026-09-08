package com.quizai.repository;

import com.quizai.entity.QuizAttempt;
import com.quizai.entity.enums.AttemptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    // ─── EXISTING METHODS ──────────────────────────────────────────────────
    List<QuizAttempt> findByUser_Id(Long userId);

    List<QuizAttempt> findByUser_IdAndQuiz_Id(Long userId, Long quizId);
    Page<QuizAttempt> findByUser_IdOrderByStartedAtDesc(Long userId, Pageable pageable);
    Optional<QuizAttempt> findByIdAndUser_Id(Long id, Long userId);
    List<QuizAttempt> findByUser_IdAndStatus(Long userId, AttemptStatus status);
    boolean existsByUser_IdAndQuiz_IdAndStatus(Long userId, Long quizId, AttemptStatus status);
    Optional<QuizAttempt> findByUser_IdAndQuiz_IdAndStatus(Long userId, Long quizId, AttemptStatus status);
    List<QuizAttempt> findByStatusAndStartedAtBefore(AttemptStatus status, LocalDateTime dateTime);
    boolean existsByUser_IdAndQuiz_IdAndStatusAndSubmittedAtAfter(Long userId, Long quizId, AttemptStatus status, LocalDateTime dateTime);
    
    // ─── STATISTICS QUERIES ─────────────────────────────────────────────────
    
    @Query("SELECT AVG(a.percentage) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Double findAveragePercentageByUserId(@Param("userId") Long userId);
    
    @Query("SELECT MAX(a.percentage) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Double findBestPercentageByUserId(@Param("userId") Long userId);
    
    @Query("SELECT SUM(a.timeTakenSeconds) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Long findTotalTimeByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(a) FROM QuizAttempt a WHERE a.status = 'COMPLETED'")
    long countCompletedAttempts();
    
    // ─── LEADERBOARD ────────────────────────────────────────────────────────
    
    @Query("SELECT a.user.id, AVG(a.percentage) as avgScore " +
           "FROM QuizAttempt a WHERE a.status = 'COMPLETED' " +
           "GROUP BY a.user.id ORDER BY avgScore DESC")
    List<Object[]> findLeaderboardData(Pageable pageable);
    
    @Query("SELECT a FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.status = 'COMPLETED' " +
           "ORDER BY a.score DESC")
    List<QuizAttempt> findByQuizIdOrderByScore(@Param("quizId") Long quizId, Pageable pageable);
    
    // ─── ADMIN ANALYTICS ──────────────────────────────────────────────────
    
    @Query("SELECT COUNT(DISTINCT a.user.id) FROM QuizAttempt a WHERE a.submittedAt >= :since")
    long countDistinctUsersBySubmittedAtAfter(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(a) FROM QuizAttempt a WHERE a.submittedAt BETWEEN :start AND :end")
    long countBySubmittedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT q.id, q.title, COUNT(a) as attemptCount " +
           "FROM QuizAttempt a JOIN a.quiz q " +
           "GROUP BY q.id, q.title " +
           "ORDER BY attemptCount DESC")
    List<Object[]> findMostPopularQuizzes();
    
    // ─── STUDENT DASHBOARD ──────────────────────────────────────────────────
    
    @Query("SELECT a FROM QuizAttempt a " +
           "LEFT JOIN FETCH a.quiz q " +
           "LEFT JOIN FETCH q.subject s " +
           "WHERE a.user.id = :userId AND a.status = 'COMPLETED' " +
           "ORDER BY a.submittedAt DESC LIMIT 5")
    List<QuizAttempt> findTop5ByUserIdOrderBySubmittedAtDesc(@Param("userId") Long userId);
    
    @Query("SELECT a.submittedAt FROM QuizAttempt a " +
           "WHERE a.user.id = :userId AND a.status = 'COMPLETED' " +
           "ORDER BY a.submittedAt DESC")
    List<LocalDateTime> findSubmittedDatesByUserId(@Param("userId") Long userId);

    // ✅ ADD THIS METHOD - Subject-wise average
   @Query("SELECT COALESCE(q.subject.name, 'General'), AVG(a.percentage) " +
       "FROM QuizAttempt a JOIN a.quiz q " +
       "WHERE a.user.id = :userId AND a.status = 'COMPLETED' " +
       "GROUP BY COALESCE(q.subject.name, 'General')")
List<Object[]> findSubjectWiseAverageByUserId(@Param("userId") Long userId);
}