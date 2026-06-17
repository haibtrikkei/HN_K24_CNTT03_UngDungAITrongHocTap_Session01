package com.example.departmentemployee.dto.request;

import com.example.departmentemployee.model.enums.EmployeeStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateEmployeeRequest(
        @Size(max = 50, message = "Employee code must be at most 50 characters")
        String code,

        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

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
        EmployeeStatus status,
        Long departmentId
) {
}
