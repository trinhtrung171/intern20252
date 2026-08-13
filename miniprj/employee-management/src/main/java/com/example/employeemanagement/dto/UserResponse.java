package com.example.employeemanagement.dto;

import com.example.employeemanagement.entity.AppUser;

/**
 * Module 9: DTO trả về thông tin user an toàn (KHÔNG bao gồm password)
 * sau khi đăng ký thành công.
 */
public record UserResponse(Long id, String username, String role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole().name());
    }
}