package com.example.departmentemployee.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateDepartmentRequest(
        @Size(max = 50, message = "Department code must be at most 50 characters")
        String code,

        @Size(max = 100, message = "Department name must be at most 100 characters")
        String name,

        @Size(max = 255, message = "Description must be at most 255 characters")
        String description,

        Boolean active
) {
}
