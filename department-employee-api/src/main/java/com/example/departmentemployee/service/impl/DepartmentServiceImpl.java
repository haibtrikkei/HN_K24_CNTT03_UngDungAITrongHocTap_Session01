package com.example.departmentemployee.service.impl;

import com.example.departmentemployee.dto.request.CreateDepartmentRequest;
import com.example.departmentemployee.dto.request.UpdateDepartmentRequest;
import com.example.departmentemployee.dto.response.DepartmentResponse;
import com.example.departmentemployee.exception.BadRequestException;
import com.example.departmentemployee.exception.ResourceNotFoundException;
import com.example.departmentemployee.model.Department;
import com.example.departmentemployee.repository.DepartmentRepository;
import com.example.departmentemployee.repository.EmployeeRepository;
import com.example.departmentemployee.service.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public DepartmentResponse create(CreateDepartmentRequest request) {
        String code = normalize(request.code());
        if (departmentRepository.existsByCodeIgnoreCase(code)) {
            throw new BadRequestException("Department code already exists: " + code);
        }
        Department department = new Department(code, request.name().trim(), trimToNull(request.description()));
        Department saved = departmentRepository.save(department);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return toResponse(getDepartment(id));
    }

    @Override
    public DepartmentResponse update(Long id, UpdateDepartmentRequest request) {
        Department department = getDepartment(id);
        if (request.code() != null && !request.code().isBlank()) {
            String newCode = normalize(request.code());
            if (!newCode.equalsIgnoreCase(department.getCode())
                    && departmentRepository.existsByCodeIgnoreCaseAndIdNot(newCode, id)) {
                throw new BadRequestException("Department code already exists: " + newCode);
            }
            department.setCode(newCode);
        }
        if (request.name() != null && !request.name().isBlank()) {
            department.setName(request.name().trim());
        }
        if (request.description() != null) {
            department.setDescription(trimToNull(request.description()));
        }
        if (request.active() != null) {
            department.setActive(request.active());
        }
        return toResponse(departmentRepository.save(department));
    }

    @Override
    public void delete(Long id) {
        Department department = getDepartment(id);
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BadRequestException("Cannot delete department because it still has employees");
        }
        departmentRepository.delete(department);
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private DepartmentResponse toResponse(Department department) {
        int employeeCount = department.getEmployees() == null ? 0 : department.getEmployees().size();
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                department.getDescription(),
                department.getActive(),
                employeeCount,
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
