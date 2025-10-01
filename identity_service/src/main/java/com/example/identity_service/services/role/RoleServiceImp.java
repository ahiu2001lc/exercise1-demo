package com.example.identity_service.services.role;


import com.example.identity_service.dto.response.permission.AssignPermissionResponse;
import com.example.identity_service.dto.response.permission.PermissionOfRoleResponse;
import com.example.identity_service.dto.response.role.RoleResponse;
import com.example.identity_service.dto.request.role.RoleCreateRequest;
import com.example.identity_service.dto.request.role.RoleUpdateRequest;
import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.entities.role.RoleEntity;
import com.example.identity_service.exception.ResourceNotFoundException;
import com.example.identity_service.repositories.permission.PermissionRepository;
import com.example.identity_service.repositories.role.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class RoleServiceImp implements RoleService{
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    public RoleEntity getRole(String id){
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found!"));
    }

    public RoleEntity createRole(RoleCreateRequest request){
        RoleEntity role = new RoleEntity();

        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        return roleRepository.save(role);
    }

    // xóa mềm
    public void softDeleteRole(String id){
        // chỉ những role chưa bị deleted
        RoleEntity role = roleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found or already deleted"));

        // Kiểm tra mapping user-role
        boolean hasUserMapping = roleRepository.existsById(role.getId());
        if (hasUserMapping) {
            throw new ResourceNotFoundException("Cannot delete role; it is still assigned to users");
        }

        // Soft-delete role
        role.setDeleted(true);
        roleRepository.save(role);
    }

    // Tìm tất cả role
    public Page<RoleResponse> getAllRoles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoleEntity> roles = roleRepository.findAll(pageable);
        return roles.map(RoleResponse::new); // map entity -> DTO
    }

    // cập nhật role
    public RoleResponse updateRole(String id, RoleUpdateRequest request) {
        RoleEntity role = getRole(id);

        // kiểm tra version client gửi có khớp không
        if (!role.getVersion().equals(request.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(RoleEntity.class, id);
        }

        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        RoleEntity savedRole = roleRepository.save(role);

        return new RoleResponse(savedRole); // dùng constructor
    }

    //gán quyền cho vai trò
    @Transactional
    public AssignPermissionResponse assignPermissions(String roleId, List<String> permissionIds) {
        RoleEntity role = getRole(roleId);

        // Lấy permissions mới từ DB
        List<PermissionEntity> pers = permissionRepository.findAllById(permissionIds);

        // Thay thế toàn bộ permissions hiện có bằng perrmissions mới
        role.setPermissions(new HashSet<>(pers));

        roleRepository.save(role);

        return new AssignPermissionResponse(role.getId(),
                pers.stream().map(PermissionEntity::getId).toList());
    }

    //danh sách quyền của vai trò
    public List<PermissionOfRoleResponse> getPermissionsByRoleId(String roleId) {
        RoleEntity role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        return role.getPermissions().stream()
                .map(p -> new PermissionOfRoleResponse(p.getId(),
                        p.getCode(),
                        p.getName(),
                        p.getResource(),
                        p.getAction(),
                        p.getDescription(),
                        p.getCreatedAt()))
                .toList();
    }
}
