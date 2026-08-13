package com.example.employeemanagement.exception;

/**
 * Module 5 - Lab 5: Ngoại lệ dùng chung khi không tìm thấy tài nguyên
 * (ví dụ: nhân viên, phòng ban). GlobalExceptionHandler sẽ chuyển nó
 * thành HTTP 404 Not Found với thông báo chi tiết.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
    }
}