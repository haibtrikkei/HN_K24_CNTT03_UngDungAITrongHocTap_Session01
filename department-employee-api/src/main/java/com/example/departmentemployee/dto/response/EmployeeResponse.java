package com.example.departmentemployee.dto.response;

import com.example.departmentemployee.model.enums.EmployeeStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String code,
        String fullName,
        String email,
        String phone,
        String position,
        BigDecimal salary,
        LocalDate hireDate,
        EmployeeStatus status,
        Long departmentId,
        String departmentCode,
        String departmentName,
        Instant createdAt,
        Instant updatedAt
) {
}
