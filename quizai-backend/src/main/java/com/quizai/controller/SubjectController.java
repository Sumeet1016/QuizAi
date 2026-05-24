
package com.quizai.controller;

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
            .map((Subject s) -> SubjectResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .iconUrl(s.getIconUrl())
                .chapterCount(s.getChapters().size())
                .questionCount((int) questionRepository.countByChapterSubjectId(s.getId()))
                .build())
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
            .map(c -> ChapterResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .orderIndex(c.getOrderIndex())
                .subjectId(subjectId)
                .subjectName(c.getSubject().getName())
                .questionCount((int) questionRepository.countByChapterId(c.getId()))
                .build())
            .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(chapters));
    }
}