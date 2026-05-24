package com.quizai.repository;

import com.quizai.entity.VerificationToken;
import com.quizai.entity.enums.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByTokenAndType(String token, TokenType type);
    void deleteByUserId(Long userId);
    void deleteByUserIdAndType(Long userId, TokenType type);
}
