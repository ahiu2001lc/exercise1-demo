package com.example.identity_service.dto.response.role;

import com.example.identity_service.entities.role.RoleEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleResponse {
    private String id;
    private String code;
    private String name;
    private String description;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RoleResponse(RoleEntity role) {
        this.id = role.getId();
        this.code = role.getCode();
        this.name = role.getName();
        this.description = role.getDescription();
        this.version = role.getVersion();
        this.createdAt = role.getCreatedAt();
        this.updatedAt = role.getUpdatedAt();
    }
}
