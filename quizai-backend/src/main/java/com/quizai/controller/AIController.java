package com.quizai.controller;

import com.quizai.dto.request.AIGenerateRequest;
import com.quizai.dto.response.AIGenerateResponse;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.GenerateQuizResult;
import com.quizai.dto.response.QuizResponse;
import com.quizai.entity.Quiz;
import com.quizai.service.AIQuestionService;
import com.quizai.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Generation", description = "Generate MCQs from study material using AI")
@SecurityRequirement(name = "bearerAuth")
public class AIController {

    private final AIQuestionService aiService;
    private final AuthUtil authUtil;

    @PostMapping("/generate")
public ResponseEntity<ApiResponse<GenerateQuizResult>> generate(
        @Valid @RequestBody AIGenerateRequest request,
        @AuthenticationPrincipal UserDetails userDetails) {

    Long userId = authUtil.getUserId(userDetails);
    GenerateQuizResult result = aiService.generateQuestions(request, userId);
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(result));
}

  @PostMapping("/preview")
@Operation(summary = "Preview AI-generated questions without saving")
public ResponseEntity<ApiResponse<AIGenerateResponse>> preview(
        @Valid @RequestBody AIGenerateRequest request) {
    return ResponseEntity.ok(
            ApiResponse.success(aiService.generatePreview(request)));
}
}