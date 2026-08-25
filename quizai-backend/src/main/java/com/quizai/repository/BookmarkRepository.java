package com.quizai.repository;

import com.quizai.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    
    // ⭐ ADD THIS METHOD
    List<Bookmark> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // ⭐ ADD THIS METHOD
    long countByUserId(Long userId);
    
    // Existing methods
    List<Bookmark> findByUserId(Long userId);
    
    Optional<Bookmark> findByUserIdAndQuestionId(Long userId, Long questionId);
    
    boolean existsByUserIdAndQuestionId(Long userId, Long questionId);
    
    void deleteByUserIdAndQuestionId(Long userId, Long questionId);
    
    // ⭐ ADD THIS - for checking if question is bookmarked
    @Query("SELECT COUNT(b) > 0 FROM Bookmark b WHERE b.user.id = :userId AND b.question.id = :questionId")
    boolean isBookmarked(@Param("userId") Long userId, @Param("questionId") Long questionId);
}