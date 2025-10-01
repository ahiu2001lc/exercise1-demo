package com.example.identity_service.dto.request.api;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
