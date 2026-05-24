package com.quizai.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder

public class GenerateQuizResult {
    private int questionsGenerated;
    private List<QuestionResponse> questions;
    private QuizInfo savedQuiz;
}
