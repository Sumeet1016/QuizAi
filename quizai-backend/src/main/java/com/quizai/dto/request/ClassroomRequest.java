package com.quizai.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassroomRequest {
    @NotBlank(message = "Classroom name is required")
    private String name;

    private String description;

    @NotBlank(message = "Subject is required")
    private String subject;
}