package com.example.identity_service.controllers.user;

import com.example.identity_service.dto.response.permission.PermissionOverrideResponse;
import com.example.identity_service.dto.response.role.AssignRoleResponse;
import com.example.identity_service.dto.response.role.RoleOfUserResponse;
import com.example.identity_service.dto.response.user.PageUsersResponse;
import com.example.identity_service.dto.response.user.UserDetailReponse;
import com.example.identity_service.dto.response.user.UserEffectivePermissionsResponse;
import com.example.identity_service.dto.response.user.UserResponse;
import com.example.identity_service.dto.request.permission.PermissionOverrideRequest;
import com.example.identity_service.dto.request.role.AssignRoleRequest;
import com.example.identity_service.dto.request.user.PasswordChangeRequest;
import com.example.identity_service.dto.request.user.UserCreateRequest;
import com.example.identity_service.dto.request.user.UserSearchRequest;
import com.example.identity_service.dto.request.user.UserUpdateRequest;
import com.example.identity_service.entities.user.AppUserEntity;
import com.example.identity_service.services.user.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class AppUserController {
    @Autowired
    private AppUserService appUserService;

    // Thêm mới 1 user
    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserCreateRequest request) {
        AppUserEntity user = appUserService.createUser(request);
        UserResponse response = new UserResponse(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Tìm user theo id
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_READ')")
    public ResponseEntity<UserDetailReponse> getUser(@PathVariable String id) {
        return ResponseEntity.ok(appUserService.getUserById(id));
    }

    // Cập nhật thông tin của user trừ password
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    public ResponseEntity<?> updateUser(@PathVariable String id,
                                        @RequestBody UserUpdateRequest request) {
        try {
            UserResponse updatedUser = appUserService.updateUser(id, request);
            return ResponseEntity.ok(updatedUser);
        } catch (ObjectOptimisticLockingFailureException e) {
            // version conflict
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Version mismatch");
        }
    }

    // Xóa user theo id
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_DELETE_ALL')")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        appUserService.softDeleteUser(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    // Tìm user theo username,full_name,email và status, phân trang theo PageUsersResponse
    @GetMapping
    @PreAuthorize("hasAuthority('USER_READ_ALL')")
    public ResponseEntity<PageUsersResponse<UserResponse>> getUsers(
            UserSearchRequest request,
            @PageableDefault(size = 20, sort = "username", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<UserResponse> page = appUserService.searchUsers(request, pageable);
        return ResponseEntity.ok(PageUsersResponse.of(page));
    }

    // Đổi mật khẩu theo id
    @PostMapping("/{id}/password")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    public ResponseEntity<?> changePassword(@PathVariable String id,
                                            @RequestBody PasswordChangeRequest request) {
        appUserService.changePassword(id, request);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // Gán vai trò cho user theo id
    @PostMapping("/{id}/roles:assign")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN_ALL')")
    public ResponseEntity<?> assignRoles(
            @PathVariable("id") String userId,
            @RequestBody AssignRoleRequest request) {
        AssignRoleResponse response = appUserService.assignRoles(userId, request.getRoleIds());
        return ResponseEntity.ok(response);
    }

    // Tìm vai trò của user theo id
    @GetMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('USER_READ')")
    public ResponseEntity<?> getRolesByUser(@PathVariable String id) {
        List<RoleOfUserResponse> roles = appUserService.getRolesByUserId(id);
        return ResponseEntity.ok(roles);
    }

    // Đặt hiệu lực cho quyền của user
    @PostMapping("/{id}/permissions:override")
    @PreAuthorize("hasAuthority('PERMISSION_OVERRIDE_ALL')")
    public ResponseEntity<?> overrideUserPermissions(
            @PathVariable String id,
            @RequestBody Map<String, List<PermissionOverrideRequest>> body
    ) {
        List<PermissionOverrideRequest> overrides = body.get("overrides");
        List<PermissionOverrideResponse> result = appUserService.overrideUserPermissions(id, overrides);
        return ResponseEntity.ok(result);
    }

    // Xem hiệu lực quyền của user
    @GetMapping("{id}/permissions:effective")
    @PreAuthorize("hasAuthority('USER_READ')")
    public ResponseEntity<UserEffectivePermissionsResponse> getEffectivePermissions(@PathVariable String id) {
        return ResponseEntity.ok(appUserService.getEffectivePermissions(id));
    }
}
