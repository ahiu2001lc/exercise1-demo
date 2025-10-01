package com.example.identity_service.controllers.auth;

import com.example.identity_service.config.JwtUtil;
import com.example.identity_service.dto.request.api.LoginRequest;
import com.example.identity_service.dto.response.api.ErrorResponse;
import com.example.identity_service.dto.response.api.LoginResponse;
import com.example.identity_service.dto.response.permission.PermissionCheckResponse;
import com.example.identity_service.repositories.user.AppUserRepository;
import com.example.identity_service.services.auth.PermissionAuth.PermissionAuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/authz")
public class AuthorizationController {
    @Autowired
    private PermissionAuthService authorizationService;

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AppUserRepository userRepo;
    public AuthorizationController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, AppUserRepository userRepo) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepo = userRepo;
    }

    @PostMapping("/check")
    public ResponseEntity<PermissionCheckResponse> checkPermission(
            @RequestBody Map<String, String> request
    ) {
        String userId = request.get("userId");
        String permissionCode = request.get("permissionCode");

        PermissionCheckResponse result = authorizationService.checkPermission(userId, permissionCode);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            // Xác thực user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Lấy permissions từ authentication
            List<String> permissions = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            // Tạo JWT token
            String token = jwtUtil.generateToken(request.getUsername(), permissions);

            // Trả về success response
            LoginResponse response = new LoginResponse(token, request.getUsername(), permissions);
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Invalid credentials",
                    "Username or password is incorrect",
                    HttpStatus.UNAUTHORIZED.value()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);

        } catch (AuthenticationException e) {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Authentication failed",
                    e.getMessage(),
                    HttpStatus.UNAUTHORIZED.value()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);

        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Internal server error",
                    "An unexpected error occurred",
                    HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
