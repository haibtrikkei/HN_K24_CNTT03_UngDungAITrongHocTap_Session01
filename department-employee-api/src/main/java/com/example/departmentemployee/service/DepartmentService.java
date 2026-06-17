package com.example.departmentemployee.service;

import com.example.departmentemployee.dto.request.CreateDepartmentRequest;
import com.example.departmentemployee.dto.request.UpdateDepartmentRequest;
import com.example.departmentemployee.dto.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse create(CreateDepartmentRequest request);
    List<DepartmentResponse> findAll();
    DepartmentResponse findById(Long id);
    DepartmentResponse update(Long id, UpdateDepartmentRequest request);
    void delete(Long id);
}
