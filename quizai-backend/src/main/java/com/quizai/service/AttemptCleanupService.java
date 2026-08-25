package com.quizai.service;

import com.quizai.entity.QuizAttempt;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.repository.QuizAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttemptCleanupService {

    private final QuizAttemptRepository attemptRepository;

    // Run at 2 AM daily to clean up stale attempts
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupStaleAttempts() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        List<QuizAttempt> staleAttempts = attemptRepository
                .findByStatusAndStartedAtBefore(AttemptStatus.IN_PROGRESS, threshold);

        int count = 0;
        for (QuizAttempt attempt : staleAttempts) {
            log.warn("Cleaning up stale attempt: {} for user {} quiz {}",
                    attempt.getId(),
                    attempt.getUser().getId(),
                    attempt.getQuiz().getId());
            attempt.setStatus(AttemptStatus.ABANDONED);//Abandoned
            attemptRepository.save(attempt);
            count++;
        }

        if (count > 0) {
            log.info("Cleaned up {} stale attempts", count);
        }
    }
}