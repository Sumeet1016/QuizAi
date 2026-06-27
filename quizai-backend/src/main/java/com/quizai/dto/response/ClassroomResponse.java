package com.quizai.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassroomResponse {
    private Long id;
    private String name;
    private String description;
    private String joinCode;
    private String subject;
    private String teacherName;
    private Long teacherId;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private Long studentCount;
    private Long testCount;
    private List<StudentInfo> students;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentInfo {
        private Long id;
        private String name;
        private String email;

        private LocalDateTime joinedAt;
    }
}