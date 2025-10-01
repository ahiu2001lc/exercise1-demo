package com.example.identity_service.dto.response.permission;

import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PermissionOverrideResponse {

    private String permissionId;

    private UserPermissionOverrideEntity.Effect effect;

    private String note;

}
