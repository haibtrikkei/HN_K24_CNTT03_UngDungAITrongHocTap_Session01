package com.example.departmentemployee.controller;

import com.example.departmentemployee.dto.request.CreateDepartmentRequest;
import com.example.departmentemployee.dto.response.DepartmentResponse;
import com.example.departmentemployee.exception.ResourceNotFoundException;
import com.example.departmentemployee.service.DepartmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DepartmentControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepartmentService departmentService;

    @Test
    void create_shouldReturnCreated() throws Exception {
        when(departmentService.create(any(CreateDepartmentRequest.class)))
                .thenReturn(departmentResponse());

        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"IT\",\"name\":\"Information Technology\",\"description\":\"Tech\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("IT"));
    }

    @Test
    void create_shouldReturnBadRequest_whenInvalidBody() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"\",\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void findAll_shouldReturnOk() throws Exception {
        when(departmentService.findAll()).thenReturn(List.of(departmentResponse()));

        mockMvc.perform(get("/api/v1/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("IT"));
    }

    @Test
    void findById_shouldReturnNotFound_whenMissing() throws Exception {
        when(departmentService.findById(99L)).thenThrow(new ResourceNotFoundException("Department not found"));

        mockMvc.perform(get("/api/v1/departments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void delete_shouldReturnOk() throws Exception {
        doNothing().when(departmentService).delete(1L);

        mockMvc.perform(delete("/api/v1/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    private DepartmentResponse departmentResponse() {
        return new DepartmentResponse(1L, "IT", "Information Technology", "Tech", true, 0, Instant.now(), Instant.now());
    }
}
