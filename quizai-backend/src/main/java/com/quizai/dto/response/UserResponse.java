package com.quizai.dto.response;

import com.quizai.entity.enums.Role;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private Boolean isVerified;
    private Boolean isBanned;
    private String profilePicture;
    private LocalDateTime createdAt;
}
