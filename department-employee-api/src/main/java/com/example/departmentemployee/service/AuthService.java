package com.example.departmentemployee.service;

import com.example.departmentemployee.dto.request.LoginRequest;
import com.example.departmentemployee.dto.request.RegisterRequest;
import com.example.departmentemployee.dto.response.AuthResponse;
import com.example.departmentemployee.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void logout(String authorizationHeader);
}
