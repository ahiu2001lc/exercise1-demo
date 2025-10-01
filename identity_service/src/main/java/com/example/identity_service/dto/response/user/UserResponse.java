package com.example.identity_service.dto.response.user;

import com.example.identity_service.entities.user.AppUserEntity;
import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse{

    private String id;
    private String username;
    private String fullName;
    private String email;
    private Short status;
    private LocalDateTime createdAt;

    public UserResponse(AppUserEntity user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.status = user.getStatus();
        this.createdAt = user.getCreatedAt();
    }
}

