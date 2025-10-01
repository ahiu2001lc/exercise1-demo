package com.example.identity_service.dto.response.role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleOfUserResponse {

    private String id;

    private String code;

    private String name;

    private String description;

    private LocalDateTime createdAt;

}
