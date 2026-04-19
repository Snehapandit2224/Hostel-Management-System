package com.hms.controller;

import com.hms.dto.request.LoginRequestDTO;
import com.hms.dto.request.RegisterRequestDTO;
import com.hms.dto.response.ApiResponse;
import com.hms.dto.response.AuthResponseDTO;
import com.hms.dto.response.UserResponseDTO;
import com.hms.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController – GRASP Controller for authentication use cases.
 *
 * POST /api/auth/register  → register any role
 * POST /api/auth/login     → authenticate, get JWT
 * GET  /api/auth/me        → get current user info
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> register(
            @Valid @RequestBody RegisterRequestDTO request) {
        AuthResponseDTO response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getCurrentUser(Authentication auth) {
        UserResponseDTO user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(ApiResponse.success(user));
    }
}
