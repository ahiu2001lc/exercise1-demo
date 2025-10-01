package com.example.identity_service.dto.response.permission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PermissionOfRoleResponse {

    private String id;

    private String code;

    private String name;

    private String resource;

    private String action;

    private String description;

    private LocalDateTime createdAt;

}
