package com.example.departmentemployee.service.impl;

import com.example.departmentemployee.dto.request.CreateEmployeeRequest;
import com.example.departmentemployee.dto.request.UpdateEmployeeRequest;
import com.example.departmentemployee.dto.response.EmployeeResponse;
import com.example.departmentemployee.exception.BadRequestException;
import com.example.departmentemployee.exception.ResourceNotFoundException;
import com.example.departmentemployee.model.Department;
import com.example.departmentemployee.model.Employee;
import com.example.departmentemployee.model.enums.EmployeeStatus;
import com.example.departmentemployee.repository.DepartmentRepository;
import com.example.departmentemployee.repository.EmployeeRepository;
import com.example.departmentemployee.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public EmployeeResponse create(CreateEmployeeRequest request) {
        String code = normalizeCode(request.code());
        String email = normalizeEmail(request.email());

        if (employeeRepository.existsByCodeIgnoreCase(code)) {
            throw new BadRequestException("Employee code already exists: " + code);
        }
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Employee email already exists: " + email);
        }

        Department department = getDepartment(request.departmentId());

        Employee employee = new Employee();
        employee.setCode(code);
        employee.setFullName(request.fullName().trim());
        employee.setEmail(email);
        employee.setPhone(trimToNull(request.phone()));
        employee.setPosition(trimToNull(request.position()));
        employee.setSalary(request.salary());
        employee.setHireDate(request.hireDate());
        employee.setStatus(EmployeeStatus.ACTIVE);
        employee.setDepartment(department);

        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(Long departmentId) {
        List<Employee> employees = departmentId == null
                ? employeeRepository.findAll()
                : employeeRepository.findByDepartmentId(departmentId);
        return employees.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEmployee(id));
    }

    @Override
    public EmployeeResponse update(Long id, UpdateEmployeeRequest request) {
        Employee employee = getEmployee(id);

        if (request.code() != null && !request.code().isBlank()) {
            String newCode = normalizeCode(request.code());
            if (!newCode.equalsIgnoreCase(employee.getCode())
                    && employeeRepository.existsByCodeIgnoreCaseAndIdNot(newCode, id)) {
                throw new BadRequestException("Employee code already exists: " + newCode);
            }
            employee.setCode(newCode);
        }
        if (request.fullName() != null && !request.fullName().isBlank()) {
            employee.setFullName(request.fullName().trim());
        }
        if (request.email() != null && !request.email().isBlank()) {
            String newEmail = normalizeEmail(request.email());
            if (!newEmail.equalsIgnoreCase(employee.getEmail())
                    && employeeRepository.existsByEmailIgnoreCaseAndIdNot(newEmail, id)) {
                throw new BadRequestException("Employee email already exists: " + newEmail);
            }
            employee.setEmail(newEmail);
        }
        if (request.phone() != null) {
            employee.setPhone(trimToNull(request.phone()));
        }
        if (request.position() != null) {
            employee.setPosition(trimToNull(request.position()));
        }
        if (request.salary() != null) {
            employee.setSalary(request.salary());
        }
        if (request.hireDate() != null) {
            employee.setHireDate(request.hireDate());
        }
        if (request.status() != null) {
            employee.setStatus(request.status());
        }
        if (request.departmentId() != null) {
            employee.setDepartment(getDepartment(request.departmentId()));
        }

        return toResponse(employeeRepository.save(employee));
    }

    @Override
    public void delete(Long id) {
        Employee employee = getEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private EmployeeResponse toResponse(Employee employee) {
        Department department = employee.getDepartment();
        return new EmployeeResponse(
                employee.getId(),
                employee.getCode(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getPosition(),
                employee.getSalary(),
                employee.getHireDate(),
                employee.getStatus(),
                department == null ? null : department.getId(),
                department == null ? null : department.getCode(),
                department == null ? null : department.getName(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }

    private String normalizeCode(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private String normalizeEmail(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
