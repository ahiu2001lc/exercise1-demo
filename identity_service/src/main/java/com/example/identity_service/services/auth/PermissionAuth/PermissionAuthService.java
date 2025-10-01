package com.example.identity_service.services.auth.PermissionAuth;

import com.example.identity_service.dto.response.permission.PermissionCheckResponse;

public interface PermissionAuthService {

    // Hàm check quyền
    PermissionCheckResponse checkPermission(String userId, String permissionCode);

    // Khi thay đổi role/permission/override thì gọi để clear cache
    void invalidateCache(String userId);
}
