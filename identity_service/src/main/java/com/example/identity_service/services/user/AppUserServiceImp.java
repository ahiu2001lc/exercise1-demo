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
import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.entities.role.RoleEntity;
import com.example.identity_service.entities.user.AppUserEntity;
import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import com.example.identity_service.entities.user.UserPermissionOverrideId;
import com.example.identity_service.exception.ResourceNotFoundException;
import com.example.identity_service.repositories.user.AppUserRepository;

import com.example.identity_service.repositories.permission.PermissionRepository;
import com.example.identity_service.repositories.role.RoleRepository;
import com.example.identity_service.repositories.user.UserPermissionOverrideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class AppUserServiceImp implements AppUserService{
    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private UserPermissionOverrideRepository userPermissionOverrideRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // tạo mới user
    public AppUserEntity createUser(UserCreateRequest request){
        AppUserEntity user = new AppUserEntity();

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setStatus(request.getStatus());

        return appUserRepository.save(user);
    }

    // câp nhật password
    public void changePassword(String id, PasswordChangeRequest request) {
        AppUserEntity user = getUser(id);

        // hash mật khẩu mới trước khi lưu
        String hashedPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(hashedPassword);

        appUserRepository.save(user);
    }

    public AppUserEntity getUser(String id){
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
    }

    // cập nhật user
    public UserResponse updateUser(String id, UserUpdateRequest request) {
        AppUserEntity user = getUser(id);

        // kiểm tra version client gửi có khớp không
        if (!user.getVersion().equals(request.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(AppUserEntity.class, id);
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setStatus(request.getStatus());

        AppUserEntity savedUser = appUserRepository.save(user);
        return new UserResponse(savedUser);
    }

    // xóa mềm
    public void softDeleteUser(String id){
        AppUserEntity user = appUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
        user.setDeleted(true);
        appUserRepository.save(user);
    }

    // tìm tất cả user và phân trang
    public Page<UserResponse> searchUsers(UserSearchRequest request, Pageable pageable) {
        Page<AppUserEntity> users = appUserRepository.searchUsers(
                request.getQ(),
                request.getStatus(),
                pageable
        );

        return users.map(user -> new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt()
        ));
    }


    //tìm chi tiết User+Role
    public UserDetailReponse getUserById(String id) {
        AppUserEntity user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // convert entity -> DTO
        UserDetailReponse dto = new UserDetailReponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setStatus(user.getStatus());

        // lấy role code
        List<String> roleCodes = user.getRoles()
                .stream()
                .map(RoleEntity::getCode)
                .collect(Collectors.toList());

        dto.setRoles(roleCodes);
        return dto;
    }

    //gán vai trò
    @Transactional
    public AssignRoleResponse assignRoles(String userId, List<String> roleIds) {
        AppUserEntity user = getUser(userId);

        // Lấy roles mới từ DB
        List<RoleEntity> roles = roleRepository.findAllById(roleIds);

        // Thay thế toàn bộ roles hiện có bằng roles mới
        user.setRoles(new HashSet<>(roles));

        appUserRepository.save(user);

        return new AssignRoleResponse(user.getId(),
                roles.stream().map(RoleEntity::getId).toList());
    }

    //danh sách vai trò của người dùng
    public List<RoleOfUserResponse> getRolesByUserId(String userId) {
        AppUserEntity user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        return user.getRoles().stream()
                .map(p -> new RoleOfUserResponse(p.getId(),
                        p.getCode(),
                        p.getName(),
                        p.getDescription(),
                        p.getCreatedAt()))
                .toList();
    }

// ghi đè quyền của người dùng
    @Transactional
    public List<PermissionOverrideResponse> overrideUserPermissions(
            String userId,
            List<PermissionOverrideRequest> overrides
    ) {
        // Lấy user
        AppUserEntity user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Xoá override cũ
        userPermissionOverrideRepository.deleteByIdUserId(userId);

        // Tạo override mới
        List<UserPermissionOverrideEntity> newOverrides = overrides.stream().map(req -> {
            PermissionEntity perm = permissionRepository.findById(req.getPermissionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

            UserPermissionOverrideEntity entity = new UserPermissionOverrideEntity();
            entity.setId(new UserPermissionOverrideId(user.getId(), perm.getId()));
            entity.setUser(user);
            entity.setPermission(perm);
            entity.setEffect(req.getEffect()); // dùng enum Effect.ALLOW / Effect.DENY
            entity.setNote(req.getNote());

            return entity;
        }).toList();

        userPermissionOverrideRepository.saveAll(newOverrides);

        // Trả response
        return newOverrides.stream()
                .map(o -> new PermissionOverrideResponse(
                        o.getPermission().getId(),
                        o.getEffect(),   // Enum sẽ được Spring convert ra "ALLOW"/"DENY"
                        o.getNote()
                ))
                .toList();
    }

    // Hiệu lực của Permission
    @Transactional(readOnly = true)
    public UserEffectivePermissionsResponse getEffectivePermissions(String userId) {
        AppUserEntity user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 1. Lấy union permission từ tất cả roles
        Set<PermissionEntity> rolePermissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .collect(Collectors.toSet());

        // 2. Áp dụng override
        Map<String, Boolean> effectiveMap = new HashMap<>();
        for (PermissionEntity perm : rolePermissions) {
            effectiveMap.put(perm.getCode(), true); // mặc định từ role
        }

        List<UserPermissionOverrideEntity> overrides = userPermissionOverrideRepository.findByUserId(userId);
        for (UserPermissionOverrideEntity override : overrides) {
            String code = override.getPermission().getCode();
            if (override.getEffect() == UserPermissionOverrideEntity.Effect.DENY) {
                effectiveMap.put(code, false); // DENY > ALLOW
            } else if (override.getEffect() == UserPermissionOverrideEntity.Effect.ALLOW) {
                effectiveMap.put(code, true);
            }
        }

        // 3. Build response
        List<UserEffectivePermissionsResponse.PermissionResult> results = effectiveMap.entrySet().stream()
                .map(e -> new UserEffectivePermissionsResponse.PermissionResult(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        return new UserEffectivePermissionsResponse(user.getId(), results);
    }

}
