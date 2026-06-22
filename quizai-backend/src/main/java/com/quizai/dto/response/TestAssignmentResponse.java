package com.quizai.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestAssignmentResponse {
    private Long id;
    private Long quizId;
    private String quizTitle;
    private Long classroomId;
    private String classroomName;
    private LocalDateTime dueDate;
    private LocalDateTime assignedAt;
    private Boolean isActive;
    private Long totalStudents;
    private Long submittedCount;
    private List<SubmissionInfo> submissions;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubmissionInfo {
        private Long studentId;
        private String studentName;
        private Boolean isSubmitted;
        private LocalDateTime submittedAt;
        private Double score;
        private Double percentage;
    }
}