// package com.quizai.controller;

// import com.quizai.dto.request.AIGenerateRequest;
// import com.quizai.dto.request.CreateQuizRequest;
// import com.quizai.dto.request.SubmitAttemptRequest;
// import com.quizai.dto.response.*;
// import com.quizai.entity.User;
// import com.quizai.repository.UserRepository;
// import com.quizai.service.AIQuestionService;
// import com.quizai.service.AttemptService;
// import com.quizai.service.QuizService;
// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.tags.Tag;
// import jakarta.validation.Valid;
// import lombok.RequiredArgsConstructor;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// // ═══════════════════════════════════════════════════════════════════════════
// //  QuizController  — /api/quizzes
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/quizzes")
// @RequiredArgsConstructor
// @Tag(name = "Quizzes", description = "Browse and manage quizzes")
// @SecurityRequirement(name = "bearerAuth")
// class QuizController {

//     private final QuizService quizService;
//     private final UserRepository userRepository;

//     /** GET /api/quizzes?subjectId=1&type=MOCK&search=newton&page=0&size=10 */
//     @GetMapping
//     @Operation(summary = "List published quizzes with optional filters")
//     public ResponseEntity<ApiResponse<PageResponse<QuizResponse>>> getQuizzes(
//             @RequestParam(required = false) Long subjectId,
//             @RequestParam(required = false) String type,
//             @RequestParam(required = false, defaultValue = "") String search,
//             @RequestParam(defaultValue = "0") int page,
//             @RequestParam(defaultValue = "10") int size) {
//         return ResponseEntity.ok(
//             ApiResponse.success(quizService.getQuizzes(subjectId, type, search, page, size)));
//     }

//     /** GET /api/quizzes/{id} */
//     @GetMapping("/{id}")
//     @Operation(summary = "Get quiz details by ID")
//     public ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id) {
//         return ResponseEntity.ok(ApiResponse.success(quizService.getById(id)));
//     }

//     /** GET /api/quizzes/mock */
//     @GetMapping("/mock")
//     @Operation(summary = "Get all published mock tests")
//     public ResponseEntity<ApiResponse<List<QuizResponse>>> getMockTests() {
//         return ResponseEntity.ok(ApiResponse.success(quizService.getMockTests()));
//     }

//     /** POST /api/quizzes — Admin only */
//     @PostMapping
//     @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
//     @Operation(summary = "Create a new quiz (Admin)")
//     public ResponseEntity<ApiResponse<QuizResponse>> create(
//             @Valid @RequestBody CreateQuizRequest request,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long adminId = getUserId(userDetails);
//         return ResponseEntity.status(HttpStatus.CREATED)
//             .body(ApiResponse.success("Quiz created", quizService.create(request, adminId)));
//     }

//     /** PUT /api/quizzes/{id}/publish — Admin only */
//     @PutMapping("/{id}/publish")
//     @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
//     @Operation(summary = "Toggle publish status of a quiz (Admin)")
//     public ResponseEntity<ApiResponse<QuizResponse>> togglePublish(@PathVariable Long id) {
//         return ResponseEntity.ok(ApiResponse.success(quizService.togglePublish(id)));
//     }

//     /** DELETE /api/quizzes/{id} — Admin only */
//     @DeleteMapping("/{id}")
//     @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
//     @Operation(summary = "Delete a quiz (Admin)")
//     public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
//         quizService.delete(id);
//         return ResponseEntity.ok(ApiResponse.success("Quiz deleted", null));
//     }

//     private Long getUserId(UserDetails ud) {
//         return userRepository.findByEmail(ud.getUsername())
//             .map(User::getId).orElseThrow();
//     }
// }

// // ═══════════════════════════════════════════════════════════════════════════
// //  AttemptController — /api/attempts
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/attempts")
// @RequiredArgsConstructor
// @Tag(name = "Attempts", description = "Start, submit and review quiz attempts")
// @SecurityRequirement(name = "bearerAuth")
// class AttemptController {

//     private final AttemptService attemptService;
//     private final UserRepository userRepository;

//     /** POST /api/attempts/start/{quizId} */
//     @PostMapping("/start/{quizId}")
//     @Operation(summary = "Start a quiz attempt — returns questions without answers")
//     public ResponseEntity<ApiResponse<QuizAttemptStartResponse>> start(
//             @PathVariable Long quizId,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         return ResponseEntity.status(HttpStatus.CREATED)
//             .body(ApiResponse.success(attemptService.startAttempt(quizId, userId)));
//     }

//     /** POST /api/attempts/{attemptId}/submit */
//     @PostMapping("/{attemptId}/submit")
//     @Operation(summary = "Submit answers and get scored result")
//     public ResponseEntity<ApiResponse<AttemptResultResponse>> submit(
//             @PathVariable Long attemptId,
//             @Valid @RequestBody SubmitAttemptRequest request,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         request.setAttemptId(attemptId);
//         Long userId = getUserId(userDetails);
//         return ResponseEntity.ok(
//             ApiResponse.success(attemptService.submitAttempt(request, userId)));
//     }

//     /** GET /api/attempts/{attemptId}/result */
//     @GetMapping("/{attemptId}/result")
//     @Operation(summary = "Get result for a completed attempt")
//     public ResponseEntity<ApiResponse<AttemptResultResponse>> getResult(
//             @PathVariable Long attemptId,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         return ResponseEntity.ok(
//             ApiResponse.success(attemptService.getResult(attemptId, userId)));
//     }

//     /** GET /api/attempts/history?page=0&size=10 */
//     @GetMapping("/history")
//     @Operation(summary = "Get paginated attempt history for current user")
//     public ResponseEntity<ApiResponse<PageResponse<RecentAttemptResponse>>> history(
//             @RequestParam(defaultValue = "0") int page,
//             @RequestParam(defaultValue = "10") int size,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         return ResponseEntity.ok(
//             ApiResponse.success(attemptService.getHistory(userId, page, size)));
//     }

//     private Long getUserId(UserDetails ud) {
//         return userRepository.findByEmail(ud.getUsername())
//             .map(User::getId).orElseThrow();
//     }
// }

// // ═══════════════════════════════════════════════════════════════════════════
// //  AIController — /api/ai
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/ai")
// @RequiredArgsConstructor
// @Tag(name = "AI Generation", description = "Generate MCQs from study material using AI")
// @SecurityRequirement(name = "bearerAuth")
// class AIController {

//     private final AIQuestionService aiService;
//     private final UserRepository userRepository;

//     /**
//      * POST /api/ai/generate
//      * Generates questions AND saves them to the database.
//      */
//     @PostMapping("/generate")
//     @Operation(summary = "Generate MCQs from pasted study material and save to DB")
//     public ResponseEntity<ApiResponse<AIGenerateResponse>> generate(
//             @Valid @RequestBody AIGenerateRequest request,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         return ResponseEntity.status(HttpStatus.CREATED)
//             .body(ApiResponse.success(aiService.generateQuestions(request, userId)));
//     }

//     /**
//      * POST /api/ai/preview
//      * Generates questions WITHOUT saving — for live preview mode.
//      */
//     @PostMapping("/preview")
//     @Operation(summary = "Preview AI-generated questions without saving")
//     public ResponseEntity<ApiResponse<AIGenerateResponse>> preview(
//             @Valid @RequestBody AIGenerateRequest request) {
//         return ResponseEntity.ok(ApiResponse.success(aiService.generatePreview(request)));
//     }

//     private Long getUserId(UserDetails ud) {
//         return userRepository.findByEmail(ud.getUsername())
//             .map(User::getId).orElseThrow();
//     }
// }
