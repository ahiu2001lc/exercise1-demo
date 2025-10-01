package com.example.identity_service.dto.response.permission;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignPermissionResponse {

    private String roleId;

    private List<String> permissionIds;
}
