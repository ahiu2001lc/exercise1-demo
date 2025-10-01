package com.example.identity_service.dto.request.role;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleCreateRequest {

    @NotBlank(message = "Mã vai trò không được để trống")
    @Pattern(
            regexp = "^[A-Z0-9._-]+$",
            message = "Mã vai trò chỉ được chứa A-Z, dấu ., _, -"
    )
    @Size(min = 3, max = 50, message = "Mã vai trò phải từ 3-50 ký tự")
    private String code;

    @NotBlank(message = "Tên vai trò không được để trống")
    @Size(min =3, max = 128, message = "Tên vai trò phải từ 3-128 ký tự")
    @Pattern(
            regexp = "^[a-zA-Z0-9._\\- ]+$",
            message = "Tên vai trò chỉ được chứa a-z, A-Z, 0-9, dấu ., _, -, và khoảng trắng"
    )
    private String name;

    private String description;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
