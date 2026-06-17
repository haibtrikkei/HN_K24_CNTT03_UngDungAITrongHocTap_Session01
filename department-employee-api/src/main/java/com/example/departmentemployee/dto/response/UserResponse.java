package com.example.departmentemployee.dto.response;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String role,
        Boolean enabled
) {
}
