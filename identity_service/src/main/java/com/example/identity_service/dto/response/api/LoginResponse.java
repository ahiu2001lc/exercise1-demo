package com.example.identity_service.dto.response.api;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private String username;
    private List<String> permissions;
    private String message;

    // Constructors
    public LoginResponse() {}

    public LoginResponse(String token, String username, List<String> permissions) {
        this.token = token;
        this.username = username;
        this.permissions = permissions;
        this.message = "Login successful";
    }
}
