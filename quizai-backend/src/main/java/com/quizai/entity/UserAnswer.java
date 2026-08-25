package com.quizai.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(name = "selected_option_id")
    private Long selectedOptionId;  // ⭐ Changed from optionId to match getter
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    @Column(name = "is_skipped")
    private Boolean isSkipped;      // ⭐ Changed from skipped to match getter

    
    
    // Getters already exist from @Getter
}