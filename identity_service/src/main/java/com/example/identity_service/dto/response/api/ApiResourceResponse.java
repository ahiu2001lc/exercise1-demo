package com.example.identity_service.dto.response.api;


import com.example.identity_service.entities.api.ApiResourceEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResourceResponse {

    private String resource;
    private String pathPattern;
    private String method;
    private String description;
    private LocalDateTime createdAt;

    public ApiResourceResponse(ApiResourceEntity api) {
        this.resource = api.getResource();
        this.pathPattern = api.getPathPattern();
        this.method = api.getMethod();
        this.description = api.getDescription();
        this.createdAt = api.getCreatedAt();
    }
}
