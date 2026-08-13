package com.example.employeemanagement.dto;

/**
 * Module 10: DTO kết quả thống kê số lượng nhân viên theo phòng ban.
 * Sinh từ câu JPQL @Query với constructor expression:
 * SELECT new ...DepartmentStatistic(d.name, COUNT(e)) FROM Employee e JOIN e.department d GROUP BY d.name
 */
public record DepartmentStatistic(String departmentName, long employeeCount) {
}