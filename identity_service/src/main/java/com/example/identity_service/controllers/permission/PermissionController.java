package com.example.identity_service.controllers.permission;

import com.example.identity_service.dto.response.api.PermissionApiResourceResponse;
import com.example.identity_service.dto.response.permission.PermissionResponse;
import com.example.identity_service.dto.request.api.PermissionApiResourceRequest;
import com.example.identity_service.dto.request.permission.PermissionCreateRequest;
import com.example.identity_service.dto.request.permission.PermissionUpdateRequest;
import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.services.permission.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;


@RestController
@RequestMapping("/permissions")
public class PermissionController {
    @Autowired
    private PermissionService permissionService;

    @PostMapping
    public ResponseEntity<PermissionResponse> createPermission(@RequestBody PermissionCreateRequest request) {
        PermissionEntity per = permissionService.createPermission(request);
        PermissionResponse response = new PermissionResponse(per);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermissionResponse> getPermission(@PathVariable String id) {
        PermissionResponse response = permissionService.getPermissionResponseById(id);
        return ResponseEntity.ok(response); // trả 200 OK
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPermissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<PermissionResponse> permissionsPage = permissionService.getAllPermissions(page, size);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", permissionsPage.getContent());
        response.put("page", permissionsPage.getNumber());
        response.put("size", permissionsPage.getSize());
        response.put("totalElements", permissionsPage.getTotalElements());
        response.put("totalPages", permissionsPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePermission(@PathVariable String id,
                                        @RequestBody PermissionUpdateRequest request) {
        try {
            PermissionResponse updatePermission = permissionService.updatePermission(id, request);
            return ResponseEntity.ok(updatePermission);
        } catch (ObjectOptimisticLockingFailureException e) {
            // version conflict
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Version mismatch");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable String id) {
        permissionService.softDeletePermission(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    // Gán api resource cho permission
    @PostMapping("/{id}/resources:assign")
    public ResponseEntity<PermissionApiResourceResponse> assignResources(
            @PathVariable("id") String id,
            @RequestBody PermissionApiResourceRequest request) {

        PermissionApiResourceResponse response = permissionService.assignResources(id, request.getResourceIds());
        return ResponseEntity.ok(response);
    }
}
