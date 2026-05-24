// package com.quizai.controller;

// import com.quizai.dto.request.CreateQuestionRequest;
// import com.quizai.dto.response.*;
// import com.quizai.entity.*;
// import com.quizai.entity.enums.Difficulty;
// import com.quizai.entity.enums.QuestionType;
// import com.quizai.exception.ResourceNotFoundException;
// import com.quizai.repository.ChapterRepository;
// import com.quizai.repository.QuestionRepository;
// import com.quizai.repository.UserRepository;

// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.tags.Tag;
// import jakarta.validation.Valid;
// import lombok.RequiredArgsConstructor;
// import org.springframework.data.domain.*;
// import org.springframework.http.*;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;
// import java.util.stream.Collectors;

// // ═══════════════════════════════════════════════════════════════════════════
// //  QuestionController — /api/questions
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/questions")
// @RequiredArgsConstructor
// @Tag(name = "Questions", description = "Question bank management")
// @SecurityRequirement(name = "bearerAuth")
// class QuestionController {

//     private final QuestionRepository questionRepository;
//     private final ChapterRepository chapterRepository;
//     private final UserRepository userRepository;

//     /**
//      * GET /api/questions
//      * Admin: see all questions.
//      * Filters: subjectId, chapterId, difficulty, type, topic
//      */
//     @GetMapping
//     @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
//     @Operation(summary = "List questions with optional filters (Admin)")
//     public ResponseEntity<ApiResponse<PageResponse<QuestionResponse>>> list(
//             @RequestParam(required = false) Long subjectId,
//             @RequestParam(required = false) Long chapterId,
//             @RequestParam(required = false) String difficulty,
//             @RequestParam(required = false) String type,
//             @RequestParam(required = false) String topic,
//             @RequestParam(defaultValue = "0") int page,
//             @RequestParam(defaultValue = "20") int size) {

//         Difficulty diff = difficulty != null
//             ? Difficulty.valueOf(difficulty.toUpperCase()) : null;
//         QuestionType qt = type != null
//             ? QuestionType.valueOf(type.toUpperCase()) : null;

//         Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
//         Page<Question> questions = questionRepository.filterQuestions(
//             subjectId, chapterId, diff, qt, topic, pageable);

//         return ResponseEntity.ok(ApiResponse.success(PageResponse.<QuestionResponse>builder()
//             .content(questions.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
//             .page(questions.getNumber())
//             .size(questions.getSize())
//             .totalElements(questions.getTotalElements())
//             .totalPages(questions.getTotalPages())
//             .last(questions.isLast())
//             .build()));
//     }

//     /** GET /api/questions/{id} */
//     @GetMapping("/{id}")
//     @Operation(summary = "Get a single question by ID")
//     public ResponseEntity<ApiResponse<QuestionResponse>> getById(@PathVariable Long id) {
//         Question q = questionRepository.findById(id)
//             .orElseThrow(() -> new ResourceNotFoundException("Question", id));
//         return ResponseEntity.ok(ApiResponse.success(toResponse(q)));
//     }

//     /** POST /api/questions — Admin only */
//     @PostMapping
//     @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
//     @Operation(summary = "Create a question manually (Admin)")
//     public ResponseEntity<ApiResponse<QuestionResponse>> create(
//             @Valid @RequestBody CreateQuestionRequest req,
//             @AuthenticationPrincipal UserDetails userDetails) {

//         User admin = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

//         Chapter chapter = req.getChapterId() != null
//             ? chapterRepository.findById(req.getChapterId())
//                 .orElseThrow(() -> new ResourceNotFoundException("Chapter", req.getChapterId()))
//             : null;

//         Question q = Question.builder()
//             .content(req.getContent())
//             .questionType(req.getQuestionType())
//             .difficulty(req.getDifficulty())
//             .explanation(req.getExplanation())
//             .topicTag(req.getTopicTag())
//             .chapter(chapter)
//             .createdBy(admin)
//             .verified(true)
//             .aiGenerated(false)
//             .build();

//         // Build options
//         List<QuestionOption> opts = req.getOptions().stream()
//             .map(o -> QuestionOption.builder()
//                 .question(q)
//                 .optionText(o.getOptionText())
//                 .optionLabel(o.getOptionLabel())
//                 .correct(o.isCorrect())
//                 .build())
//             .collect(Collectors.toList());
//         q.setOptions(opts);

//         Question saved = questionRepository.save(q);
//         return ResponseEntity.status(HttpStatus.CREATED)
//             .body(ApiResponse.success("Question created", toResponse(saved)));
//     }

//     /** DELETE /api/questions/{id} — Admin only */
//     @DeleteMapping("/{id}")
//     @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
//     @Operation(summary = "Delete a question (Admin)")
//     public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
//         if (!questionRepository.existsById(id))
//             throw new ResourceNotFoundException("Question", id);
//         questionRepository.deleteById(id);
//         return ResponseEntity.ok(ApiResponse.success("Question deleted", null));
//     }

//     // ── DTO mapper ────────────────────────────────────────────────────────
//     private QuestionResponse toResponse(Question q) {
//         List<OptionResponse> opts = q.getOptions().stream()
//             .map(o -> OptionResponse.builder()
//                 .id(o.getId())
//                 .optionText(o.getOptionText())
//                 .optionLabel(o.getOptionLabel())
//                 .correct(o.isCorrect())
//                 .build())
//             .collect(Collectors.toList());

//         return QuestionResponse.builder()
//             .id(q.getId())
//             .content(q.getContent())
//             .questionType(q.getQuestionType().name())
//             .difficulty(q.getDifficulty().name())
//             .explanation(q.getExplanation())
//             .topicTag(q.getTopicTag())
//             .chapterId(q.getChapter() != null ? q.getChapter().getId() : null)
//             .chapterName(q.getChapter() != null ? q.getChapter().getName() : null)
//             .aiGenerated(q.isAiGenerated())
//             .options(opts)
//             .createdAt(q.getCreatedAt())
//             .build();
//     }
// }

// // ═══════════════════════════════════════════════════════════════════════════
// //  BookmarkController — /api/bookmarks
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/bookmarks")
// @RequiredArgsConstructor
// @Tag(name = "Bookmarks", description = "Save and retrieve bookmarked questions")
// @SecurityRequirement(name = "bearerAuth")
// class BookmarkController {

//     private final BookmarkRepository bookmarkRepository;
//     private final QuestionRepository questionRepository;
//     private final UserRepository userRepository;

//     /** GET /api/bookmarks */
//     @GetMapping
//     @Operation(summary = "Get all bookmarked questions for current user")
//     public ResponseEntity<ApiResponse<List<QuestionResponse>>> getBookmarks(
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         List<Bookmark> bookmarks = bookmarkRepository.findByUserIdOrderByCreatedAtDesc(userId);

//         List<QuestionResponse> questions = bookmarks.stream()
//             .map(b -> {
//                 Question q = b.getQuestion();
//                 List<OptionResponse> opts = q.getOptions().stream()
//                     .map(o -> OptionResponse.builder()
//                         .id(o.getId()).optionText(o.getOptionText())
//                         .optionLabel(o.getOptionLabel()).correct(o.isCorrect()).build())
//                     .collect(Collectors.toList());
//                 return QuestionResponse.builder()
//                     .id(q.getId()).content(q.getContent())
//                     .questionType(q.getQuestionType().name())
//                     .difficulty(q.getDifficulty().name())
//                     .explanation(q.getExplanation())
//                     .options(opts).build();
//             })
//             .collect(Collectors.toList());

//         return ResponseEntity.ok(ApiResponse.success(questions));
//     }

//     /** POST /api/bookmarks/{questionId} — toggle bookmark */
//     @PostMapping("/{questionId}")
//     @Operation(summary = "Toggle bookmark on a question (add if not bookmarked, remove if already bookmarked)")
//     public ResponseEntity<ApiResponse<String>> toggle(
//             @PathVariable Long questionId,
//             @AuthenticationPrincipal UserDetails userDetails) {

//         Long userId = getUserId(userDetails);

//         if (bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId)) {
//             bookmarkRepository.deleteByUserIdAndQuestionId(userId, questionId);
//             return ResponseEntity.ok(ApiResponse.success("Bookmark removed"));
//         }

//         User user = userRepository.findById(userId).orElseThrow();
//         Question question = questionRepository.findById(questionId)
//             .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));

//         Bookmark bookmark = Bookmark.builder().user(user).question(question).build();
//         bookmarkRepository.save(bookmark);
//         return ResponseEntity.ok(ApiResponse.success("Question bookmarked"));
//     }

//     /** GET /api/bookmarks/{questionId}/status */
//     @GetMapping("/{questionId}/status")
//     @Operation(summary = "Check if a question is bookmarked by current user")
//     public ResponseEntity<ApiResponse<Boolean>> status(
//             @PathVariable Long questionId,
//             @AuthenticationPrincipal UserDetails userDetails) {
//         Long userId = getUserId(userDetails);
//         boolean bookmarked = bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId);
//         return ResponseEntity.ok(ApiResponse.success(bookmarked));
//     }

//     private Long getUserId(UserDetails ud) {
//         return userRepository.findByEmail(ud.getUsername()).map(User::getId).orElseThrow();
//     }
// }

// // ═══════════════════════════════════════════════════════════════════════════
// //  SubjectController — /api/subjects
// // ═══════════════════════════════════════════════════════════════════════════
// @RestController
// @RequestMapping("/api/subjects")
// @RequiredArgsConstructor
// @Tag(name = "Subjects & Chapters", description = "Browse subjects and chapters")
// class SubjectController {

//     private final SubjectRepository subjectRepository;
//     private final ChapterRepository chapterRepository;
//     private final QuestionRepository questionRepository;

//     /** GET /api/subjects */
//     @GetMapping
//     @Operation(summary = "Get all active subjects")
//     public ResponseEntity<ApiResponse<List<SubjectResponse>>> list() {
//         List<SubjectResponse> subjects = subjectRepository.findByActiveTrue().stream()
//             .map(s -> SubjectResponse.builder()
//                 .id(s.getId())
//                 .name(s.getName())
//                 .description(s.getDescription())
//                 .iconUrl(s.getIconUrl())
//                 .chapterCount(s.getChapters().size())
//                 .questionCount((int) questionRepository.countByChapterSubjectId(s.getId()))
//                 .build())
//             .collect(Collectors.toList());
//         return ResponseEntity.ok(ApiResponse.success(subjects));
//     }

//     /** GET /api/subjects/{id}/chapters */
//     @GetMapping("/{subjectId}/chapters")
//     @Operation(summary = "Get chapters for a subject, ordered by index")
//     public ResponseEntity<ApiResponse<List<ChapterResponse>>> chapters(
//             @PathVariable Long subjectId) {
//         List<ChapterResponse> chapters = chapterRepository
//             .findBySubjectIdAndActiveTrueOrderByOrderIndex(subjectId).stream()
//             .map(c -> ChapterResponse.builder()
//                 .id(c.getId())
//                 .name(c.getName())
//                 .description(c.getDescription())
//                 .orderIndex(c.getOrderIndex())
//                 .subjectId(subjectId)
//                 .subjectName(c.getSubject().getName())
//                 .questionCount((int) questionRepository.countByChapterId(c.getId()))
//                 .build())
//             .collect(Collectors.toList());
//         return ResponseEntity.ok(ApiResponse.success(chapters));
//     }
// }
