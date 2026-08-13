package com.example.employeemanagement;

import com.example.employeemanagement.repository.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Module 1: Test tích hợp - khởi động toàn bộ Spring Context
 * kết nối PostgreSQL thật (profile dev) và kiểm tra hệ thống hoạt động.
 */
@SpringBootTest
class EmployeeManagementApplicationTests {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void contextLoads_andDatabaseConnected() {
        assertThat(departmentRepository).isNotNull();
        assertThat(departmentRepository.count()).isGreaterThanOrEqualTo(0);
    }
}