package com.quizai.controller;

import com.quizai.entity.Chapter;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.ChapterResponse;
import com.quizai.repository.ChapterRepository;
import com.quizai.repository.QuestionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chapters")
@RequiredArgsConstructor
@Tag(name = "Chapters", description = "Browse chapters")
public class ChapterController {

    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;

    @GetMapping
    @Operation(summary = "Get all active chapters")
    public ResponseEntity<ApiResponse<List<ChapterResponse>>> getAllChapters() {
        List<ChapterResponse> chapters = chapterRepository.findByIsActiveTrue().stream()
                .map(c -> ChapterResponse.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .description(c.getDescription())
                        .orderIndex(c.getOrderIndex())
                        .subjectId(c.getSubject().getId())
                        .subjectName(c.getSubject().getName())
                        .questionCount((int) questionRepository.countByChapterId(c.getId()))
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(chapters));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get chapter by ID")
    public ResponseEntity<ApiResponse<ChapterResponse>> getChapterById(@PathVariable Long id) {
        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chapter not found with id: " + id));

        ChapterResponse response = ChapterResponse.builder()
                .id(chapter.getId())
                .name(chapter.getName())
                .description(chapter.getDescription())
                .orderIndex(chapter.getOrderIndex())
                .subjectId(chapter.getSubject().getId())
                .subjectName(chapter.getSubject().getName())
                .questionCount((int) questionRepository.countByChapterId(chapter.getId()))
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}