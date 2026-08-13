package com.example.employeemanagement.dto;

import com.example.employeemanagement.entity.Employee;

/**
 * Module 4/5: DTO trả về cho client (REST API và giao diện web).
 * Không lộ trực tiếp Entity, chỉ chứa các trường cần thiết.
 */
public record EmployeeResponse(
        Long id,
        String code,
        String name,
        String email,
        Long departmentId,
        String departmentName
) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment() != null ? employee.getDepartment().getId() : null,
                employee.getDepartment() != null ? employee.getDepartment().getName() : null
        );
    }
}