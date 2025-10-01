package com.example.identity_service.dto.request.role;

import lombok.Data;
import java.util.List;

@Data
public class AssignRoleRequest {
    private List<String> roleIds;
}
