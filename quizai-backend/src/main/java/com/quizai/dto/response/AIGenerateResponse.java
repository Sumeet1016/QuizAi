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
public class AIGenerateResponse {

    private int questionsGenerated;

    private List<QuestionResponse> questions;

    private Long quizId; // new
    private String quizTitle;
}