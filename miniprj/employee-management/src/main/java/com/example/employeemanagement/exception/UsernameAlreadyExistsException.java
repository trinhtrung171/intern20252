package com.example.employeemanagement.exception;

/**
 * Module 9: Ngoại lệ khi username đăng ký đã tồn tại.
 * Được GlobalExceptionHandler chuyển thành HTTP 409 Conflict.
 */
public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String username) {
        super("Tên đăng nhập '" + username + "' đã tồn tại");
    }
}