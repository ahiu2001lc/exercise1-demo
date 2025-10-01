package com.example.identity_service.dto.response.api;

import lombok.Data;

@Data
public class ErrorResponse {
    private String error;
    private String message;
    private int status;

    // Default constructor
    public ErrorResponse() {}

    // Constructor with parameters
    public ErrorResponse(String error, String message, int status) {
        this.error = error;
        this.message = message;
        this.status = status;
    }
}
