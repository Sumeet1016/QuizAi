package com.quizai.controller;

import com.quizai.entity.Chapter;
import com.quizai.entity.Subject;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.ChapterResponse;
import com.quizai.dto.response.SubjectResponse;
import com.quizai.repository.ChapterRepository;
import com.quizai.repository.QuestionRepository;
import com.quizai.repository.SubjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
@Tag(name = "Subjects & Chapters", description = "Browse subjects and chapters")
public class SubjectController {

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;

    @GetMapping
    @Operation(summary = "Get all active subjects")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> list() {

        List<SubjectResponse> subjects = subjectRepository.findByIsActiveTrue().stream()
                .map(subject -> {
                    int chapterCount = chapterRepository.countBySubjectId(subject.getId());
                    int questionCount = (int) questionRepository.countByChapterSubjectId(subject.getId());

                    return SubjectResponse.builder()
                            .id(subject.getId())
                            .name(subject.getName())
                            .description(subject.getDescription())
                            .iconUrl(subject.getIconUrl())
                            .chapterCount(chapterCount)
                            .questionCount(questionCount)
                            .build();
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(subjects));
    }

    @GetMapping("/{subjectId}/chapters")
    @Operation(summary = "Get chapters for a subject, ordered by index")
    public ResponseEntity<ApiResponse<List<ChapterResponse>>> chapters(
            @PathVariable Long subjectId) {

        List<ChapterResponse> chapters = chapterRepository
                .findBySubjectIdAndIsActiveTrueOrderByOrderIndex(subjectId)
                .stream()
                .map(chapter -> ChapterResponse.builder()
                        .id(chapter.getId())
                        .name(chapter.getName())
                        .description(chapter.getDescription())
                        .orderIndex(chapter.getOrderIndex())
                        .subjectId(subjectId)
                        .subjectName("") // Empty string to avoid lazy loading
                        .questionCount((int) questionRepository.countByChapterId(chapter.getId()))
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(chapters));
    }
}