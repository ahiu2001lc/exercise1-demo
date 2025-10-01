package com.example.identity_service.dto.request.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RoleUpdateRequest {
    @NotBlank(message = "Mã vai trò không được để trống")
    @Pattern(
            regexp = "^[A-Z0-9._-]+$",
            message = "Mã vai trò chỉ được chứa A-Z, dấu ., _, -"
    )
    private String code;

    @NotBlank(message = "Tên vai trò không được để trống")
    private String name;

    private String description;

    private Long version;

}
