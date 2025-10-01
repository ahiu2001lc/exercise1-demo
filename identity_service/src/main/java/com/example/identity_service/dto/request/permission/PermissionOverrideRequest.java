package com.example.identity_service.dto.request.permission;

import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import lombok.Data;

@Data
public class PermissionOverrideRequest {
    private String permissionId;
    private UserPermissionOverrideEntity.Effect effect;
    private String note;
}
