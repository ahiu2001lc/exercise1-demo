package com.example.identity_service.dto.response.role;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignRoleResponse {

    private String userId;

    private List<String> roleIds;

}
