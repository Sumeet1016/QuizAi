package com.quizai.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestAssignmentRequest {
    @NotNull
    private Long quizId;

    @NotNull
    private Long classroomId;

    @NotNull
    private LocalDateTime dueDate;
}