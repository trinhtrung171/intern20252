package com.example.employeemanagement.dto;

import com.example.employeemanagement.entity.AppUser;

/**
 * Module 9: DTO trả về sau khi đăng nhập API thành công:
 * token JWT + thông tin user để client hiển thị / lưu trữ.
 */
public record AuthResponse(String token, String username, String role) {

    public static AuthResponse from(String token, AppUser user) {
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }
}