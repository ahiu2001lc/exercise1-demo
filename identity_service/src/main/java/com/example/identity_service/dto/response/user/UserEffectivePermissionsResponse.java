package com.example.identity_service.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEffectivePermissionsResponse {
    private String userId;
    private List<PermissionResult> EffectivePermissions;
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PermissionResult {
        private String code;
        private boolean granted;
    }
}
