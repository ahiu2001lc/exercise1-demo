package com.example.identity_service.dto.request.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSearchRequest {
    private String q;       // tìm theo username+fullName+email
    private Integer status; // lọc theo status
}
