package com.quizai.dto.response;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SubjectResponse {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private List<ChapterResponse> chapters;
    private Integer chapterCount;
    private Integer questionCount;
}
