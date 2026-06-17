package com.example.departmentemployee.dto.response;

import java.time.Instant;

public record DepartmentResponse(
        Long id,
        String code,
        String name,
        String description,
        Boolean active,
        int employeeCount,
        Instant createdAt,
        Instant updatedAt
) {
}
