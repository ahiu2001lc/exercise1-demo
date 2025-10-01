package com.example.identity_service.dto.response.permission;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PermissionCheckResponse {
    private boolean granted;
    private String reason;
}
