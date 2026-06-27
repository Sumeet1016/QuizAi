package com.quizai.controller;

import com.quizai.dto.request.CreateQuizRequest;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.PageResponse;
import com.quizai.dto.response.QuizResponse;
import com.quizai.service.QuizService;
import com.quizai.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
@Tag(name = "Quizzes", description = "Browse and manage quizzes")
@SecurityRequirement(name = "bearerAuth")
public class QuizController {

    private final QuizService quizService;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;


    @GetMapping
    @Operation(summary = "List published quizzes with optional filters")
    public ResponseEntity<ApiResponse<PageResponse<QuizResponse>>> getQuizzes(
                    @RequestParam(required = false) Long subjectId,
                    @RequestParam(required = false) String type,
                    @RequestParam(required = false, defaultValue = "") String search,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

            User user = getCurrentUser();

            return ResponseEntity.ok(
                            ApiResponse.success(
                                            quizService.getQuizzes(subjectId, type, search, page, size, user.getId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get quiz details by ID")
    public ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(quizService.getById(id)));
    }

    @GetMapping("/mock")
    @Operation(summary = "Get all published mock tests")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> getMockTests() {
        return ResponseEntity.ok(
                ApiResponse.success(quizService.getMockTests()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN','TEACHER')")
    @Operation(summary = "Create a new quiz (Admin)")
    public ResponseEntity<ApiResponse<QuizResponse>> create(
            @Valid @RequestBody CreateQuizRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long adminId = authUtil.getUserId(userDetails);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Quiz created",
                        quizService.create(request, adminId)));
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN','TEACHER')")
    @Operation(summary = "Toggle publish status of a quiz (Admin)")
    public ResponseEntity<ApiResponse<QuizResponse>> togglePublish(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(quizService.togglePublish(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN','TEACHER')")
    @Operation(summary = "Delete a quiz (Admin)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.ok(
                ApiResponse.success("Quiz deleted", null));
    }

    private User getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String email = auth.getName();
    return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
}
}