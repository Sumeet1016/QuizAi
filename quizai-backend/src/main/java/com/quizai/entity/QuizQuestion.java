package com.quizai.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Join table between Quiz and Question.
 * Stores per-question marks and order within a quiz.
 */
@Entity
@Table(name = "quiz_questions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column
    @Builder.Default
    private Integer marks = 4;

    @Column(name = "order_index")
    private Integer orderIndex;
}
