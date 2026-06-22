package com.quizai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_submissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "test_assignment_id", "student_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_assignment_id", nullable = false)
    private TestAssignment testAssignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    // Reference to the quiz attempt if the student took the quiz
    @Column(name = "attempt_id")
    private Long attemptId;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isSubmitted = false;

    private LocalDateTime submittedAt;

    private Double score;

    private Double percentage;
}