package com.example.departmentemployee.service;

import com.example.departmentemployee.dto.request.CreateEmployeeRequest;
import com.example.departmentemployee.dto.request.UpdateEmployeeRequest;
import com.example.departmentemployee.dto.response.EmployeeResponse;
import com.example.departmentemployee.exception.BadRequestException;
import com.example.departmentemployee.model.Department;
import com.example.departmentemployee.model.Employee;
import com.example.departmentemployee.model.enums.EmployeeStatus;
import com.example.departmentemployee.repository.DepartmentRepository;
import com.example.departmentemployee.repository.EmployeeRepository;
import com.example.departmentemployee.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {
    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    DepartmentRepository departmentRepository;

    @InjectMocks
    EmployeeServiceImpl employeeService;

    @Test
    void create_shouldCreateEmployee_whenValidData() {
        Department department = department();
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "emp001", "Nguyen Van A", "A@Example.com", "0900", "Developer",
                BigDecimal.valueOf(1000), LocalDate.of(2026, 6, 17), 1L);
        when(employeeRepository.existsByCodeIgnoreCase("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmailIgnoreCase("a@example.com")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(10L);
            employee.setCreatedAt(Instant.now());
            employee.setUpdatedAt(Instant.now());
            return employee;
        });

        EmployeeResponse response = employeeService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.code()).isEqualTo("EMP001");
        assertThat(response.email()).isEqualTo("a@example.com");
        assertThat(response.departmentId()).isEqualTo(1L);
    }

    @Test
    void create_shouldThrowBadRequest_whenEmailExists() {
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "EMP001", "Nguyen Van A", "a@example.com", null, null,
                null, null, 1L);
        when(employeeRepository.existsByCodeIgnoreCase("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmailIgnoreCase("a@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("email already exists");
    }

    @Test
    void findAll_shouldFilterByDepartment_whenDepartmentIdProvided() {
        when(employeeRepository.findByDepartmentId(1L)).thenReturn(List.of(employee()));

        List<EmployeeResponse> responses = employeeService.findAll(1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).departmentId()).isEqualTo(1L);
    }

    @Test
    void update_shouldUpdateEmployeeStatus() {
        Employee existing = employee();
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = employeeService.update(10L, new UpdateEmployeeRequest(
                null, null, null, null, null, null, null, EmployeeStatus.ON_LEAVE, null));

        assertThat(response.status()).isEqualTo(EmployeeStatus.ON_LEAVE);
    }

    private Department department() {
        Department department = new Department("IT", "IT", null);
        department.setId(1L);
        department.setActive(true);
        department.setCreatedAt(Instant.now());
        department.setUpdatedAt(Instant.now());
        return department;
    }

    private Employee employee() {
        Employee employee = new Employee();
        employee.setId(10L);
        employee.setCode("EMP001");
        employee.setFullName("Nguyen Van A");
        employee.setEmail("a@example.com");
        employee.setStatus(EmployeeStatus.ACTIVE);
        employee.setDepartment(department());
        employee.setCreatedAt(Instant.now());
        employee.setUpdatedAt(Instant.now());
        return employee;
    }
}
