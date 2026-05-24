package com.quizai.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Stores the student's answer for each question in an attempt.
 */
@Entity
@Table(name = "user_answers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption; // null = skipped

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "time_spent_seconds")
    private Integer timeSpentSeconds;

    @Column(name = "is_bookmarked")
    @Builder.Default
    private Boolean isBookmarked = false;
}
