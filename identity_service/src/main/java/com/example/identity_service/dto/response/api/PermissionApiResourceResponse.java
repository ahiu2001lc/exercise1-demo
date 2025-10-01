package com.example.identity_service.dto.response.api;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class PermissionApiResourceResponse {
    private String permissionId;
    private List<String> resourceIds;

    public PermissionApiResourceResponse(String permissionId, List<String> resourceIds) {
        this.permissionId = permissionId;
        this.resourceIds = resourceIds;
    }
}
