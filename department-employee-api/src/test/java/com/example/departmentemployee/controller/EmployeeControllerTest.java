package com.example.departmentemployee.controller;

import com.example.departmentemployee.dto.request.CreateEmployeeRequest;
import com.example.departmentemployee.dto.response.EmployeeResponse;
import com.example.departmentemployee.model.enums.EmployeeStatus;
import com.example.departmentemployee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EmployeeService employeeService;

    @Test
    void create_shouldReturnCreated() throws Exception {
        when(employeeService.create(any(CreateEmployeeRequest.class))).thenReturn(employeeResponse());

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"EMP001\",\"fullName\":\"Nguyen Van A\",\"email\":\"a@example.com\",\"phone\":\"0900\",\"position\":\"Developer\",\"salary\":1000,\"hireDate\":\"2026-06-17\",\"departmentId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("EMP001"));
    }

    @Test
    void create_shouldReturnBadRequest_whenInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"EMP001\",\"fullName\":\"Nguyen Van A\",\"email\":\"invalid\",\"departmentId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void findAll_shouldReturnOk() throws Exception {
        when(employeeService.findAll(null)).thenReturn(List.of(employeeResponse()));

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].email").value("a@example.com"));
    }

    @Test
    void findAll_shouldFilterByDepartment() throws Exception {
        when(employeeService.findAll(1L)).thenReturn(List.of(employeeResponse()));

        mockMvc.perform(get("/api/v1/employees?departmentId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].departmentId").value(1));
    }

    private EmployeeResponse employeeResponse() {
        return new EmployeeResponse(
                10L, "EMP001", "Nguyen Van A", "a@example.com", "0900", "Developer",
                BigDecimal.valueOf(1000), LocalDate.of(2026, 6, 17), EmployeeStatus.ACTIVE,
                1L, "IT", "Information Technology", Instant.now(), Instant.now());
    }
}
