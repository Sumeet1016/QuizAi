package com.quizai.repository;

import com.quizai.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {

    List<UserAnswer> findByAttemptId(Long attemptId);

    @Query("SELECT ua.question.chapter.name, " +
           "SUM(CASE WHEN ua.isCorrect = true THEN 1 ELSE 0 END) as correct, " +
           "COUNT(ua) as total " +
           "FROM UserAnswer ua WHERE ua.attempt.user.id = :userId " +
           "GROUP BY ua.question.chapter.name")
    List<Object[]> findChapterPerformanceByUserId(Long userId);

    @Query("SELECT ua FROM UserAnswer ua WHERE ua.attempt.user.id = :userId " +
           "AND ua.isBookmarked = true")
    List<UserAnswer> findBookmarkedByUserId(Long userId);
}
