package com.taskflow.user.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String bio;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
