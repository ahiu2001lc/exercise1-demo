package com.example.identity_service.services.user;

import com.example.identity_service.dto.response.permission.PermissionOverrideResponse;
import com.example.identity_service.dto.response.role.AssignRoleResponse;
import com.example.identity_service.dto.response.role.RoleOfUserResponse;
import com.example.identity_service.dto.response.user.UserDetailReponse;
import com.example.identity_service.dto.response.user.UserEffectivePermissionsResponse;
import com.example.identity_service.dto.response.user.UserResponse;
import com.example.identity_service.dto.request.permission.PermissionOverrideRequest;
import com.example.identity_service.dto.request.user.PasswordChangeRequest;
import com.example.identity_service.dto.request.user.UserCreateRequest;
import com.example.identity_service.dto.request.user.UserSearchRequest;
import com.example.identity_service.dto.request.user.UserUpdateRequest;
import com.example.identity_service.entities.user.AppUserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AppUserService {
    AppUserEntity createUser(UserCreateRequest request);

    void changePassword(String id, PasswordChangeRequest request);

    AppUserEntity getUser(String id);

    UserResponse updateUser(String id, UserUpdateRequest request);

    void softDeleteUser(String id);

    Page<UserResponse> searchUsers(UserSearchRequest request, Pageable pageable);

    UserDetailReponse getUserById(String id);

    AssignRoleResponse assignRoles(String userId, List<String> roleIds);

    List<RoleOfUserResponse> getRolesByUserId(String userId);

    List<PermissionOverrideResponse> overrideUserPermissions(String userId, List<PermissionOverrideRequest> overrides);

    UserEffectivePermissionsResponse getEffectivePermissions(String userId);
}
