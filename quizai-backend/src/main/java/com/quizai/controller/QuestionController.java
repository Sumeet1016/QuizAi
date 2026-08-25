package com.quizai.controller;

import com.quizai.dto.request.CreateQuestionRequest;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.QuestionResponse;
import com.quizai.dto.response.QuestionResponse.OptionResponse;
import com.quizai.dto.response.PageResponse;
import com.quizai.entity.Chapter;
import com.quizai.entity.Question;
import com.quizai.entity.QuestionOption;
import com.quizai.entity.User;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.ChapterRepository;
import com.quizai.repository.QuestionRepository;
import com.quizai.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Tag(name = "Questions", description = "Question bank management")
@SecurityRequirement(name = "bearerAuth")
@Transactional
public class QuestionController {

    private final QuestionRepository questionRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "List questions with optional filters (Admin)")
    public ResponseEntity<ApiResponse<PageResponse<QuestionResponse>>> list(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String topic,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Difficulty diff = difficulty != null
                ? Difficulty.valueOf(difficulty.toUpperCase())
                : null;
        QuestionType qt = type != null
                ? QuestionType.valueOf(type.toUpperCase())
                : null;

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Question> questions = questionRepository.filterQuestions(
                subjectId, chapterId, diff, qt, topic, pageable);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.<QuestionResponse>builder()
                .content(questions.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .pageNumber(questions.getNumber())
                .pageSize(questions.getSize())
                .totalElements(questions.getTotalElements())
                .totalPages(questions.getTotalPages())
                .last(questions.isLast())
                .build()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single question by ID")
    public ResponseEntity<ApiResponse<QuestionResponse>> getById(@PathVariable Long id) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", id));

        return ResponseEntity.ok(ApiResponse.success(toResponse(q)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','TEACHER')")
    @Operation(summary = "Create a question manually (Admin)")
    public ResponseEntity<ApiResponse<QuestionResponse>> create(
            @Valid @RequestBody CreateQuestionRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        Chapter chapter = req.getChapterId() != null
                ? chapterRepository.findById(req.getChapterId())
                        .orElseThrow(() -> new ResourceNotFoundException("Chapter", req.getChapterId()))
                : null;

        Question q = Question.builder()
                .content(req.getContent())
                .questionType(req.getQuestionType())
                .difficulty(req.getDifficulty())
                .explanation(req.getExplanation())
                .topicTag(req.getTopicTag())
                .chapter(chapter)
                .createdBy(admin)
                .isVerified(true)
                .isAiGenerated(false)
                .build();

       List<QuestionOption> opts = req.getOptions().stream()
        .map(o -> QuestionOption.builder()
                .question(q)
                .optionText(o.getOptionText())
                .optionLabel(o.getOptionLabel())
                .isCorrect(o.getIsCorrect())
                .build())
        .collect(Collectors.toList());

        q.setOptions(opts);

        Question saved = questionRepository.save(q);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question created", toResponse(saved)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Delete a question (Admin)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        if (!questionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Question", id);
        }

        questionRepository.deleteById(id);

        return ResponseEntity.ok(ApiResponse.success("Question deleted", null));
    }

    private QuestionResponse toResponse(Question q) {
            List<OptionResponse> opts = q.getOptions().stream()
                            .map(o -> OptionResponse.builder()
                                            .id(o.getId())
                                            .optionText(o.getOptionText())
                                            .optionLabel(o.getOptionLabel())
                                            .isCorrect(o.getIsCorrect())
                                            .build())
                            .collect(Collectors.toList());

            return QuestionResponse.builder()
                            .id(q.getId())
                            .content(q.getContent())
                            .questionType(q.getQuestionType())
                            .difficulty(q.getDifficulty())
                            .explanation(q.getExplanation())
                            .chapterId(q.getChapter() != null ? q.getChapter().getId() : null)
                            .chapterName(q.getChapter() != null ? q.getChapter().getName() : null)
                            .isAiGenerated(q.getIsAiGenerated())
                            .options(opts)
                            .createdAt(q.getCreatedAt())
                            .build();
    }
}