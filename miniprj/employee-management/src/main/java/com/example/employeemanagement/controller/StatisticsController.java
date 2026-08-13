package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.DepartmentStatistic;
import com.example.employeemanagement.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Module 10 - Lab 10: REST API thống kê báo cáo.
 * GET /api/statistics/by-department: số nhân viên theo từng phòng ban.
 * Yêu cầu đăng nhập (JWT) - thuộc nhánh /api/** của SecurityConfig.
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final EmployeeService employeeService;

    public StatisticsController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/by-department")
    public ResponseEntity<List<DepartmentStatistic>> countEmployeesByDepartment() {
        return ResponseEntity.ok(employeeService.countEmployeesByDepartment());
    }
}