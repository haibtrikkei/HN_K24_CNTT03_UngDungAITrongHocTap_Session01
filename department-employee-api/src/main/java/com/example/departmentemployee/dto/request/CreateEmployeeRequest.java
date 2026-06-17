package com.example.departmentemployee.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateEmployeeRequest(
        @NotBlank(message = "Employee code is required")
        @Size(max = 50, message = "Employee code must be at most 50 characters")
        String code,

        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email is invalid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @Size(max = 30, message = "Phone must be at most 30 characters")
        String phone,

        @Size(max = 100, message = "Position must be at most 100 characters")
        String position,

        @DecimalMin(value = "0.0", inclusive = true, message = "Salary must be greater than or equal to 0")
        BigDecimal salary,

        LocalDate hireDate,

        @NotNull(message = "Department id is required")
        Long departmentId
) {
}
