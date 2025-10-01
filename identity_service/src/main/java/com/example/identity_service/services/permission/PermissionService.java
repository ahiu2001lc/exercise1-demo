package com.example.identity_service.services.permission;

import com.example.identity_service.dto.request.permission.PermissionCreateRequest;
import com.example.identity_service.dto.request.permission.PermissionUpdateRequest;
import com.example.identity_service.dto.response.api.PermissionApiResourceResponse;
import com.example.identity_service.dto.response.permission.PermissionResponse;
import com.example.identity_service.entities.permission.PermissionEntity;
import org.springframework.data.domain.Page;

import java.util.List;

public interface PermissionService {

    PermissionEntity createPermission(PermissionCreateRequest request);

    PermissionEntity getPermissionById(String id);

    PermissionResponse getPermissionResponseById(String id);

    Page<PermissionResponse> getAllPermissions(int page, int size);

    PermissionResponse updatePermission(String id, PermissionUpdateRequest request);

    void softDeletePermission(String id);

    PermissionApiResourceResponse assignResources(String permissionId, List<String> resourceIds);

}
