package com.example.departmentemployee.service;

import com.example.departmentemployee.dto.request.CreateDepartmentRequest;
import com.example.departmentemployee.dto.request.UpdateDepartmentRequest;
import com.example.departmentemployee.dto.response.DepartmentResponse;
import com.example.departmentemployee.exception.BadRequestException;
import com.example.departmentemployee.exception.ResourceNotFoundException;
import com.example.departmentemployee.model.Department;
import com.example.departmentemployee.repository.DepartmentRepository;
import com.example.departmentemployee.repository.EmployeeRepository;
import com.example.departmentemployee.service.impl.DepartmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {
    @Mock
    DepartmentRepository departmentRepository;

    @Mock
    EmployeeRepository employeeRepository;

    @InjectMocks
    DepartmentServiceImpl departmentService;

    @Test
    void create_shouldCreateDepartment_whenCodeIsUnique() {
        CreateDepartmentRequest request = new CreateDepartmentRequest("it", "IT", "Tech");
        Department saved = department(1L, "IT", "IT");
        when(departmentRepository.existsByCodeIgnoreCase("IT")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenReturn(saved);

        DepartmentResponse response = departmentService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.code()).isEqualTo("IT");
        verify(departmentRepository).save(any(Department.class));
    }

    @Test
    void create_shouldThrowBadRequest_whenCodeExists() {
        CreateDepartmentRequest request = new CreateDepartmentRequest("IT", "IT", null);
        when(departmentRepository.existsByCodeIgnoreCase("IT")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void findAll_shouldReturnDepartments() {
        when(departmentRepository.findAll()).thenReturn(List.of(department(1L, "IT", "IT")));

        List<DepartmentResponse> responses = departmentService.findAll();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).code()).isEqualTo("IT");
    }

    @Test
    void update_shouldUpdateDepartment() {
        Department existing = department(1L, "IT", "IT");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DepartmentResponse response = departmentService.update(1L, new UpdateDepartmentRequest("HR", "Human Resource", "HR desc", true));

        assertThat(response.code()).isEqualTo("HR");
        assertThat(response.name()).isEqualTo("Human Resource");
    }

    @Test
    void delete_shouldThrowBadRequest_whenDepartmentHasEmployees() {
        Department existing = department(1L, "IT", "IT");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.existsByDepartmentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> departmentService.delete(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("still has employees");
    }

    @Test
    void findById_shouldThrowNotFound_whenDepartmentMissing() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Department department(Long id, String code, String name) {
        Department department = new Department(code, name, null);
        department.setId(id);
        department.setActive(true);
        department.setCreatedAt(Instant.now());
        department.setUpdatedAt(Instant.now());
        return department;
    }
}
