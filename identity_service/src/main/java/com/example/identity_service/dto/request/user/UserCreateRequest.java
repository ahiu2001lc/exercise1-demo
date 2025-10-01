package com.example.identity_service.dto.request.user;


import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateRequest {

    @NotBlank(message = "Username không được để trống")
    @Size(min = 3, max = 32, message = "Username phải từ 3–32 ký tự")
    @Pattern(
            regexp = "^[a-z0-9._-]+$",
            message = "Username chỉ được chứa a-z, 0-9, dấu ., _, -"
    )
    private String username;

    @NotBlank(message = "Password không được để trống")
    @Size(min = 8, message = "Password phải tối thiểu 8 ký tự")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
            message = "Password phải chứa cả chữ và số"
    )
    private String password;

    private String fullName;

    @Email(message = "Email không hợp lệ")
    private String email;

    private Short status = 1;

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
