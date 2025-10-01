package com.example.identity_service.dto.response.permission;

import com.example.identity_service.entities.permission.PermissionEntity;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionResponse {
    private String id;
    private String code;
    private String name;
    private String resource;
    private String action;
    private String description;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PermissionResponse(PermissionEntity per) {
        this.id = per.getId();
        this.code = per.getCode();
        this.name = per.getName();
        this.resource = per.getResource();
        this.action = per.getAction();
        this.description = per.getDescription();
        this.version = per.getVersion();
        this.createdAt = per.getCreatedAt();
        this.updatedAt = per.getUpdatedAt();
    }
}
