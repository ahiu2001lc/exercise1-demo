package com.example.identity_service.dto.request.permission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PermissionUpdateRequest {
    @NotBlank(message = "Quyền hạn không được để trống")
    @Size(min = 3, max = 32, message = "Quyền hạn phải từ 3–32 ký tự")
    @Pattern(
            regexp = "^[A-Z0-9._-]+$",
            message = "Mã quyền hạn chỉ được chứa A-Z, dấu ., _, -"
    )
    private String code;

    @NotBlank(message = "Tên quyền hạn không được để trống")
    @Size(min = 3, max = 32, message = "Quyền hạn phải từ 3–32 ký tự")
    @Pattern(
            regexp = "^[a-z]+$",
            message = "Tên quyền hạn chỉ được chứa a-z"
    )
    private String name;

    @NotBlank(message = "Nguồn không được để trống")
    private String resource;

    @NotBlank(message = "Hành động không được để trống")
    private String action;

    private String description;

    private Long version;

}
