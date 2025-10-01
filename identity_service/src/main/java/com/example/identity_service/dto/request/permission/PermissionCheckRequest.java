package com.example.identity_service.dto.request.permission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PermissionCheckRequest {
    private String userId;
    private String permissionCode;
}
