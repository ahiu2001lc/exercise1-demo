package com.example.identity_service.services.auth.PermissionAuth;

import com.example.identity_service.dto.response.permission.PermissionCheckResponse;
import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import com.example.identity_service.repositories.role.RolePermissionRepository;
import com.example.identity_service.repositories.user.UserPermissionOverrideRepository;
import com.example.identity_service.repositories.user.UserRoleRepository;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
public class PermissionAuthServiceImp implements PermissionAuthService{

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private UserPermissionOverrideRepository userPermissionOverrideRepository;

    // Cache theo userId -> map<permissionCode, PermissionResult>
    private final Cache<String, Map<String, PermissionCheckResponse>> cache =
            Caffeine.newBuilder()
                    .expireAfterWrite(Duration.ofMinutes(10)) // TTL 10 phút
                    .maximumSize(10000)
                    .build();


     // Hàm check quyền
    public PermissionCheckResponse checkPermission(String userId, String permissionCode) {
        Map<String, PermissionCheckResponse> effectivePermissions =
                cache.get(userId, this::loadEffectivePermissions);

        return effectivePermissions.getOrDefault(
                permissionCode,
                new PermissionCheckResponse(false, "Not granted")
        );
    }

    // Kiểm tra hiệu lực quyền
    private Map<String, PermissionCheckResponse> loadEffectivePermissions(String userId) {
        Map<String, PermissionCheckResponse> result = new HashMap<>();

        // 1. Lấy tất cả roleIds của user
        List<String> roleIds = userRoleRepository.findAllRoleIdsByUserId(userId);

        // 2. Lấy tất cả permissionCode từ role
        List<String> rolePermissions = rolePermissionRepository.findCodesByRoleIds(roleIds);
        for (String code : rolePermissions) {
            result.put(code, new PermissionCheckResponse(true, "Granted by role"));
        }

        // 3. Lấy override
        List<UserPermissionOverrideEntity> overrides = userPermissionOverrideRepository.findByUserId(userId);
        for (UserPermissionOverrideEntity o : overrides) {
            String permCode = o.getPermission().getCode();
            if (o.getEffect() == UserPermissionOverrideEntity.Effect.ALLOW) {
                result.put(permCode, new PermissionCheckResponse(true, "Granted by user override"));
            } else if (o.getEffect() == UserPermissionOverrideEntity.Effect.DENY) {
                result.put(permCode, new PermissionCheckResponse(false, "Denied by user override"));
            }
        }

        return result;
    }

     //Khi thay đổi role/permission/override thì gọi để clear cache
    public void invalidateCache(String userId) {
        cache.invalidate(userId);
    }
}
