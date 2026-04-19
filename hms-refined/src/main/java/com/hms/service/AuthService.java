package com.hms.service;

import com.hms.dto.request.LoginRequestDTO;
import com.hms.dto.request.RegisterRequestDTO;
import com.hms.dto.response.AuthResponseDTO;
import com.hms.dto.response.UserResponseDTO;

public interface AuthService {
    AuthResponseDTO register(RegisterRequestDTO request);
    UserResponseDTO createUserByAdmin(RegisterRequestDTO request);
    AuthResponseDTO login(LoginRequestDTO request);
    UserResponseDTO getCurrentUser(String username);
}
