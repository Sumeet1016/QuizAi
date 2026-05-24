package com.quizai.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChapterResponse {
    private Long id;
    private Long subjectId;
    private String subjectName;
    private String name;
    private String description;
    private Integer orderIndex;
    private Integer questionCount;
}
