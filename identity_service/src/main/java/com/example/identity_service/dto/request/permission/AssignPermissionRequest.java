package com.example.identity_service.dto.request.permission;

import lombok.Data;
import java.util.List;

@Data
public class AssignPermissionRequest {
    private List<String> permissionIds;
}
