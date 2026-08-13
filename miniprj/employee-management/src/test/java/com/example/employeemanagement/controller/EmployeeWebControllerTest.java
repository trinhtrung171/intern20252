package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.repository.AppUserRepository;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.security.JwtUtil;
import com.example.employeemanagement.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Module 6 - Lab 6 + Module 9: Test giao diện web Thymeleaf.
 * Module 9: giả lập user ADMIN đã đăng nhập (@WithMockUser) vì web yêu cầu xác thực,
 * POST form kèm CSRF token (.with(csrf())).
 */
@WebMvcTest(EmployeeWebController.class)
@WithMockUser(roles = "ADMIN")
class EmployeeWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private DepartmentRepository departmentRepository;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private AppUserRepository appUserRepository;

    private static final String LIST_VIEW = "employees/list";
    private static final String ADD_VIEW = "employees/add";
    private static final String SEARCH_VIEW = "employees/search";

    @Test
    void list_showsEmployeesFromDatabase() throws Exception {
        Department it = new Department("IT", "Phòng công nghệ thông tin");
        it.setId(1L);
        when(employeeService.findAll(null, null))
                .thenReturn(List.of(new EmployeeResponse(1L, "EMP-1", "Nguyen Van An", "an@example.com", 1L, "IT")));
        when(employeeService.count()).thenReturn(1L);

        mockMvc.perform(get("/employees/list"))
                .andExpect(status().isOk())
                .andExpect(view().name(LIST_VIEW))
                .andExpect(model().attributeExists("employees"))
                .andExpect(model().attribute("total", 1L));
    }

    @Test
    void showAddForm_hasEmptyEmployeeAndDepartments() throws Exception {
        when(departmentRepository.findAllByOrderByNameAsc()).thenReturn(List.of(new Department()));
        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name(ADD_VIEW))
                .andExpect(model().attributeExists("employee", "departments"));
    }

    @Test
    void addEmployee_valid_redirectsToList() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class)))
                .thenReturn(new EmployeeResponse(2L, "EMP-2", "Tran Thi Binh", "binh@example.com", 1L, "IT"));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", "Tran Thi Binh");
        form.add("email", "binh@example.com");
        form.add("departmentId", "1");

        mockMvc.perform(post("/employees/add").with(csrf()).params(form))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/list"));

        verify(employeeService).create(any(EmployeeRequest.class));
    }

    @Test
    void addEmployee_invalid_reShowsFormWithErrors() throws Exception {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", "");
        form.add("email", "sai-dinh-dang");
        form.add("departmentId", "1");

        when(departmentRepository.findAllByOrderByNameAsc()).thenReturn(List.of(new Department()));

        mockMvc.perform(post("/employees/add").with(csrf()).params(form))
                .andExpect(status().isOk())
                .andExpect(view().name(ADD_VIEW))
                .andExpect(model().attributeHasFieldErrors("employee", "name", "email"));
    }

    @Test
    void search_returnsResultsOnSamePage() throws Exception {
        when(employeeService.findAll(eq("an"), eq(null)))
                .thenReturn(List.of(new EmployeeResponse(1L, "EMP-1", "Nguyen Van An", "an@example.com", 1L, "IT")));
        when(departmentRepository.findAllByOrderByNameAsc()).thenReturn(List.of(new Department()));

        mockMvc.perform(get("/employees/search").param("name", "an"))
                .andExpect(status().isOk())
                .andExpect(view().name(SEARCH_VIEW))
                .andExpect(model().attributeExists("results", "departments"))
                .andExpect(model().attribute("searchName", "an"));
    }
}