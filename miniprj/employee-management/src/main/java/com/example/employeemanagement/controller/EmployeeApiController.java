package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API quản lý nhân viên.
 * <p>
 * - Module 3 (Lab 3): khởi đầu với dữ liệu in-memory (MockEmployeeService).
 * - Module 4 (Lab 4): chuyển sang dữ liệu thật từ database qua EmployeeService (JPA),
 *   bổ sung đầy đủ CRUD + tìm kiếm theo tên / phòng ban.
 * - Module 5 (Lab 5): @Valid kiểm tra dữ liệu đầu vào, lỗi xử lý tập trung
 *   tại GlobalExceptionHandler.
 * - Module 8 (Lab 8): GET /api/employees/count sử dụng cache 1 phút.
 * - Module 9 (Lab 9): bảo mật JWT - GET mọi user đã đăng nhập đều xem được,
 *   POST/PUT/DELETE yêu cầu vai trò ADMIN (@PreAuthorize), vi phạm trả 403.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeApiController {

    private final EmployeeService employeeService;

    public EmployeeApiController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Danh sách toàn bộ nhân viên (kèm tìm kiếm theo tên và/hoặc phòng ban).
     * Ví dụ: /api/employees?name=an&departmentId=1
     */
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.ok(employeeService.findAll(name, departmentId));
    }

    /**
     * Module 8 - Lab 8: Báo cáo tổng số nhân viên (kết quả được cache 1 phút).
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> count() {
        return ResponseEntity.ok(Map.of("total", employeeService.count()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    /** Module 9: Chỉ ADMIN mới được thêm nhân viên. */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(request));
    }

    /** Module 9: Chỉ ADMIN mới được cập nhật nhân viên. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.update(id, request));
    }

    /** Module 9: Chỉ ADMIN mới được xóa nhân viên. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}