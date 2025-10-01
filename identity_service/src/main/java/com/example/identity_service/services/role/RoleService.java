package com.example.identity_service.services.role;

import com.example.identity_service.dto.response.permission.AssignPermissionResponse;
import com.example.identity_service.dto.response.permission.PermissionOfRoleResponse;
import com.example.identity_service.dto.response.role.RoleResponse;
import com.example.identity_service.dto.request.role.RoleCreateRequest;
import com.example.identity_service.dto.request.role.RoleUpdateRequest;
import com.example.identity_service.entities.role.RoleEntity;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RoleService {

    RoleEntity getRole(String id);

    RoleEntity createRole(RoleCreateRequest request);

    void softDeleteRole(String id);

    Page<RoleResponse> getAllRoles(int page, int size);

    RoleResponse updateRole(String id, RoleUpdateRequest request);

    AssignPermissionResponse assignPermissions(String roleId, List<String> permissionIds);

    List<PermissionOfRoleResponse> getPermissionsByRoleId(String roleId);
}
