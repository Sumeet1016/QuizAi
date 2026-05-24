package com.quizai.controller;

import com.quizai.dto.request.SubmitAttemptRequest;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.AttemptResultResponse;
import com.quizai.dto.response.PageResponse;
import com.quizai.dto.response.QuizAttemptStartResponse;
import com.quizai.dto.response.RecentAttemptResponse;
import com.quizai.service.AttemptService;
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
@RequestMapping("/api/attempts")
@RequiredArgsConstructor
@Tag(name = "Attempts", description = "Start, submit and review quiz attempts")
@SecurityRequirement(name = "bearerAuth")
public class AttemptController {

    private final AttemptService attemptService;
    private final AuthUtil authUtil;

    @PostMapping("/start/{quizId}")
    @Operation(summary = "Start a quiz attempt — returns questions without answers")
    public ResponseEntity<ApiResponse<QuizAttemptStartResponse>> start(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = authUtil.getUserId(userDetails);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        attemptService.startAttempt(quizId, userId)));
    }

    @PostMapping("/{attemptId}/submit")
    @Operation(summary = "Submit answers and get scored result")
    public ResponseEntity<ApiResponse<AttemptResultResponse>> submit(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitAttemptRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        request.setAttemptId(attemptId);
        Long userId = authUtil.getUserId(userDetails);

        return ResponseEntity.ok(
                ApiResponse.success(
                        attemptService.submitAttempt(request, userId)));
    }

    @GetMapping("/{attemptId}/result")
    @Operation(summary = "Get result for a completed attempt")
    public ResponseEntity<ApiResponse<AttemptResultResponse>> getResult(
            @PathVariable Long attemptId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = authUtil.getUserId(userDetails);

        return ResponseEntity.ok(
                ApiResponse.success(
                        attemptService.getResult(attemptId, userId)));
    }

    @GetMapping("/history")
    @Operation(summary = "Get paginated attempt history for current user")
    public ResponseEntity<ApiResponse<PageResponse<RecentAttemptResponse>>> history(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = authUtil.getUserId(userDetails);

        return ResponseEntity.ok(
                ApiResponse.success(
                        attemptService.getHistory(userId, page, size)));
    }
}