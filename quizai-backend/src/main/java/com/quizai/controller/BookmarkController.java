package com.quizai.controller;

import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.QuestionResponse;
import com.quizai.entity.Bookmark;
import com.quizai.entity.Question;
import com.quizai.entity.QuestionOption;
import com.quizai.entity.User;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.BookmarkRepository;
import com.quizai.repository.QuestionRepository;
import com.quizai.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
@Tag(name = "Bookmarks", description = "Save and retrieve bookmarked questions")
@SecurityRequirement(name = "bearerAuth")
public class BookmarkController {

    private final BookmarkRepository bookmarkRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get all bookmarked questions for current user")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getBookmarks(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        List<Bookmark> bookmarks = bookmarkRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<QuestionResponse> questions = bookmarks.stream()
                .map(bookmark -> {
                    Question q = bookmark.getQuestion();

                    List<QuestionResponse.OptionResponse> opts = q.getOptions().stream()
                            .map((QuestionOption option) -> {
                                return QuestionResponse.OptionResponse.builder()
                                        .id(option.getId())
                                        .optionText(option.getOptionText())
                                        .optionLabel(option.getOptionLabel())
                                        .isCorrect(option.getIsCorrect())
                                        .build();
                            })
                            .collect(Collectors.toList());

                    return QuestionResponse.builder()
                            .id(q.getId())
                            .chapterId(q.getChapter() != null ? q.getChapter().getId() : null)
                            .chapterName(q.getChapter() != null ? q.getChapter().getName() : null)
                            .content(q.getContent())
                            .questionType(q.getQuestionType())
                            .difficulty(q.getDifficulty())
                            .explanation(q.getExplanation())
                            .isAiGenerated(q.getIsAiGenerated())
                            .isVerified(q.getIsVerified())
                            .options(opts)
                            .createdAt(q.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(questions));
    }

    @PostMapping("/{questionId}")
    @Operation(summary = "Toggle bookmark on a question")
    public ResponseEntity<ApiResponse<String>> toggle(
            @PathVariable Long questionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        if (bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId)) {
            bookmarkRepository.deleteByUserIdAndQuestionId(userId, questionId);
            return ResponseEntity.ok(ApiResponse.success("Bookmark removed"));
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));

        Bookmark bookmark = Bookmark.builder()
                .user(user)
                .question(question)
                .build();

        bookmarkRepository.save(bookmark);

        return ResponseEntity.ok(ApiResponse.success("Question bookmarked"));
    }

    @GetMapping("/{questionId}/status")
    @Operation(summary = "Check if a question is bookmarked by current user")
    public ResponseEntity<ApiResponse<Boolean>> status(
            @PathVariable Long questionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        boolean bookmarked = bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId);

        return ResponseEntity.ok(ApiResponse.success(bookmarked));
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}