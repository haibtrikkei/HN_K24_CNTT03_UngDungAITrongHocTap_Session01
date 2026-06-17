package com.example.departmentemployee.service;

import com.example.departmentemployee.dto.request.CreateEmployeeRequest;
import com.example.departmentemployee.dto.request.UpdateEmployeeRequest;
import com.example.departmentemployee.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {
    EmployeeResponse create(CreateEmployeeRequest request);
    List<EmployeeResponse> findAll(Long departmentId);
    EmployeeResponse findById(Long id);
    EmployeeResponse update(Long id, UpdateEmployeeRequest request);
    void delete(Long id);
}
