package com.quizai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterResponse {
    private Long id;
    private String name;
    private String description;
    private Integer orderIndex;
    private Long subjectId;
    private String subjectName;
    private Integer questionCount;
}