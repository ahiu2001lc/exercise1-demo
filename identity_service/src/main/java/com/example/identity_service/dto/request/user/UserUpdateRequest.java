package com.example.identity_service.dto.request.user;

import jakarta.validation.constraints.Email;
import lombok.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserUpdateRequest {

    private String fullName;

    @Email(message = "Email không hợp lệ")
    private String email;

    private Short status;

    private Long version;

}