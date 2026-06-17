package com.example.departmentemployee.repository;

import com.example.departmentemployee.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByDepartmentId(Long departmentId);
    List<Employee> findByDepartmentId(Long departmentId);
}
