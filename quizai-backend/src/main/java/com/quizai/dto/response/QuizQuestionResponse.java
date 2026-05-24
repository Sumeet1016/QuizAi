package com.quizai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionResponse {

    private Long questionId;

    private Integer orderIndex;

    private String content;

    private String questionType;

    private String difficulty;

    private Double marks;

    private List<OptionResponse> options;
}