package com.example.departmentemployee.service.impl;

import com.example.departmentemployee.dto.request.LoginRequest;
import com.example.departmentemployee.dto.request.RegisterRequest;
import com.example.departmentemployee.dto.response.AuthResponse;
import com.example.departmentemployee.dto.response.UserResponse;
import com.example.departmentemployee.exception.BadRequestException;
import com.example.departmentemployee.model.UserAccount;
import com.example.departmentemployee.model.enums.Role;
import com.example.departmentemployee.repository.UserAccountRepository;
import com.example.departmentemployee.security.JwtUtil;
import com.example.departmentemployee.service.AuthService;
import com.example.departmentemployee.service.TokenBlacklistService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthServiceImpl(UserAccountRepository userAccountRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil,
                           TokenBlacklistService tokenBlacklistService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase();
        if (userAccountRepository.existsByUsername(username)) {
            throw new BadRequestException("Username already exists: " + username);
        }
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.USER);
        user.setEnabled(true);
        UserAccount saved = userAccountRepository.save(user);
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getFullName(), saved.getRole().name(), saved.getEnabled());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim().toLowerCase(), request.password())
        );
        String username = authentication.getName();
        UserAccount user = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtUtil.getExpirationMs(), user.getUsername(), user.getRole().name());
    }

    @Override
    public void logout(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        if (!jwtUtil.isValid(token)) {
            throw new BadRequestException("Invalid token");
        }
        String jti = jwtUtil.getJti(token);
        Instant expiresAt = jwtUtil.getExpiration(token).toInstant();
        tokenBlacklistService.blacklist(jti, expiresAt);
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BadRequestException("Missing Bearer token");
        }
        return authorizationHeader.substring(7);
    }
}
