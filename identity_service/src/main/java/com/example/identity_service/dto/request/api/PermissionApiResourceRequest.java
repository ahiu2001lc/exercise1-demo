package com.example.identity_service.dto.request.api;

import lombok.Data;

import java.util.List;

@Data
public class PermissionApiResourceRequest {
    private List<String> resourceIds;
}
