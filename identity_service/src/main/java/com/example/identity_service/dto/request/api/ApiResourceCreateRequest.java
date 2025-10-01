package com.example.identity_service.dto.request.api;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApiResourceCreateRequest {

    @NotBlank(message = "Không được để trống")
    private String resource;

    @NotBlank(message = "Không được để trống")
    private String pathPattern;

    @NotBlank(message = "Không được để trống")
    private String method;

    @NotBlank(message = "Không được để trống")
    private String description;

}
