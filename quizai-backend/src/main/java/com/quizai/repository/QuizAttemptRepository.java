package com.quizai.repository;

import com.quizai.entity.QuizAttempt;
import com.quizai.entity.enums.AttemptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

       Page<QuizAttempt> findByUser_IdOrderByStartedAtDesc(Long userId, Pageable pageable);

       Optional<QuizAttempt> findByIdAndUser_Id(Long id, Long userId);

       List<QuizAttempt> findByUser_IdAndStatus(Long userId, AttemptStatus status);

       boolean existsByUser_IdAndQuiz_IdAndStatus(Long userId, Long quizId, AttemptStatus status);

    @Query("SELECT AVG(a.percentage) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Double findAveragePercentageByUserId(Long userId);

    @Query("SELECT MAX(a.percentage) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Double findBestPercentageByUserId(Long userId);

    @Query("SELECT SUM(a.timeTakenSeconds) FROM QuizAttempt a WHERE a.user.id = :userId AND a.status = 'COMPLETED'")
    Long findTotalTimeByUserId(Long userId);

    @Query("SELECT COUNT(a) FROM QuizAttempt a WHERE a.status = 'COMPLETED'")
    long countCompletedAttempts();

    // For leaderboard: rank by average score across all quizzes
    @Query("SELECT a.user.id, AVG(a.percentage) as avgScore " +
           "FROM QuizAttempt a WHERE a.status = 'COMPLETED' " +
           "GROUP BY a.user.id ORDER BY avgScore DESC")
    List<Object[]> findLeaderboardData(Pageable pageable);

    // For quiz-specific leaderboard
    @Query("SELECT a FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.status = 'COMPLETED' " +
           "ORDER BY a.score DESC")
    List<QuizAttempt> findByQuizIdOrderByScore(Long quizId, Pageable pageable);

    List<QuizAttempt> findByUser_IdOrderByStartedAtDesc(Long userId);
    
    List<QuizAttempt> findByUser_Id(Long userId);
}
