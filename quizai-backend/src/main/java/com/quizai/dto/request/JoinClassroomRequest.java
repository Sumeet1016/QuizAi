package com.quizai.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JoinClassroomRequest {
    @NotBlank(message = "Join code is required")
    private String joinCode;
}