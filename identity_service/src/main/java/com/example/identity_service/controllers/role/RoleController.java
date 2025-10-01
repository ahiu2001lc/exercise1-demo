package com.example.identity_service.controllers.role;

import com.example.identity_service.dto.response.permission.AssignPermissionResponse;
import com.example.identity_service.dto.response.permission.PermissionOfRoleResponse;
import com.example.identity_service.dto.response.role.RoleResponse;
import com.example.identity_service.dto.request.permission.AssignPermissionRequest;
import com.example.identity_service.dto.request.role.RoleCreateRequest;
import com.example.identity_service.dto.request.role.RoleUpdateRequest;
import com.example.identity_service.entities.role.RoleEntity;
import com.example.identity_service.services.role.RoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/roles")
public class RoleController {
    @Autowired
    private RoleService roleService;

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> getRole(@PathVariable String id) {
        RoleEntity entity = roleService.getRole(id);
        RoleResponse response = new RoleResponse(entity); // dùng constructor
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody RoleCreateRequest request) {
        RoleEntity role = roleService.createRole(request);
        RoleResponse response = new RoleResponse(role);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable String id) {
        roleService.softDeleteRole(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<RoleResponse> rolesPage = roleService.getAllRoles(page, size);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", rolesPage.getContent());
        response.put("page", rolesPage.getNumber());
        response.put("size", rolesPage.getSize());
        response.put("totalElements", rolesPage.getTotalElements());
        response.put("totalPages", rolesPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable String id,
                                        @RequestBody RoleUpdateRequest request) {
        try {
            RoleResponse updatedRole = roleService.updateRole(id, request);
            return ResponseEntity.ok(updatedRole);
        } catch (ObjectOptimisticLockingFailureException e) {
            // version conflict
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Version mismatch");
        }
    }

    @PostMapping("/{id}/permissions:assign")
    public ResponseEntity<?> assignPermissions(
            @PathVariable("id") String roleId,
            @RequestBody AssignPermissionRequest request) {
        AssignPermissionResponse response = roleService.assignPermissions(roleId, request.getPermissionIds());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<?> getPermissionsByRole(@PathVariable String id) {
        List<PermissionOfRoleResponse> permissions = roleService.getPermissionsByRoleId(id);
        return ResponseEntity.ok(permissions);
    }
}
