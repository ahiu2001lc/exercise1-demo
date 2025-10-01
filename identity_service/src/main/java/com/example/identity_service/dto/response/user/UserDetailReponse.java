package com.example.identity_service.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetailReponse {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private Short status;
    private List<String> roles;

}
