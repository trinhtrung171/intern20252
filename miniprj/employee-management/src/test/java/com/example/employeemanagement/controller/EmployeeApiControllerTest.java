package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.AppUserRepository;
import com.example.employeemanagement.security.JwtUtil;
import com.example.employeemanagement.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Module 3/5/8/9: Test REST API Employee: CRUD, tìm kiếm, validation lỗi (400),
 * không tìm thấy (404), thống kê số lượng (cache).
 * Module 9: mọi request giả lập user ADMIN đã đăng nhập (@WithMockUser),
 * POST/PUT thêm token CSRF (.with(csrf())) vì form login bật CSRF.
 */
@WebMvcTest(EmployeeApiController.class)
@WithMockUser(roles = "ADMIN")
class EmployeeApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private AppUserRepository appUserRepository;

    private EmployeeResponse sampleResponse() {
        return new EmployeeResponse(1L, "EMP-2026-1", "Nguyen Van An", "an@example.com", 1L, "IT");
    }

    @Test
    void findAll_returnsList() throws Exception {
        when(employeeService.findAll(null, null)).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nguyen Van An"))
                .andExpect(jsonPath("$[0].departmentName").value("IT"));
    }

    @Test
    void findAll_withSearchParams_delegatesToService() throws Exception {
        when(employeeService.findAll("an", 1L)).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/employees").param("name", "an").param("departmentId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("an@example.com"));
    }

    @Test
    void count_returnsTotal() throws Exception {
        when(employeeService.count()).thenReturn(3L);

        mockMvc.perform(get("/api/employees/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void findById_returnsEmployee() throws Exception {
        when(employeeService.findById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("EMP-2026-1"));
    }

    @Test
    void findById_missing_returns404WithMessage() throws Exception {
        when(employeeService.findById(99L)).thenThrow(new ResourceNotFoundException("Employee", "id", 99L));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found with id : '99'"));
    }

    @Test
    void create_validRequest_returns201() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest("Nguyen Van An", "an@example.com", 1L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_nullName_returns400WithFieldError() throws Exception {
        // name = null chỉ vi phạm @NotBlank (các ràng buộc khác bỏ qua null),
        // nên thông báo lỗi trả về xác định
        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest(null, "an@example.com", 1L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").value("Tên không được để trống"));
    }

    @Test
    void create_shortName_returns400WithSizeMessage() throws Exception {
        // name = "A" (1 ký tự) chỉ vi phạm @Size(min=2)
        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest("A", "an@example.com", 1L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("Tên phải có từ 2 đến 100 ký tự"));
    }

    @Test
    void create_invalidEmail_returns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest("Nguyen Van An", "khong-phai-email", 1L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void create_missingDepartment_returns400() throws Exception {
        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest("Nguyen Van An", "an@example.com", null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.departmentId").exists());
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/employees").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_callsService() throws Exception {
        when(employeeService.update(eq(1L), any(EmployeeRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/employees/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmployeeRequest("Nguyen Van An", "an@example.com", 1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nguyen Van An"));
    }
}