package com.example.employeemanagement.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Module 2 - Lab 2: UtilityService.
 * Là một Bean được đánh dấu @Service, được Spring IoC Container quản lý.
 * Cung cấp các tiện ích dùng chung: chuẩn hóa chuỗi, tự động sinh mã nhân viên.
 */
@Service
public class UtilityService {

    /**
     * Chuẩn hóa tên: bỏ khoảng trắng thừa, viết hoa chữ cái đầu mỗi từ.
     * Ví dụ: "  nguyen  van  AN " -> "Nguyen Van An"
     */
    public String formatName(String name) {
        if (name == null || name.isBlank()) {
            return name;
        }
        String trimmed = name.trim().replaceAll("\\s+", " ");
        String[] words = trimmed.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1).toLowerCase(Locale.ROOT))
                  .append(' ');
            }
        }
        return sb.toString().trim();
    }

    /**
     * Tự động sinh mã nhân viên dựa trên thời gian hiện tại.
     * Ví dụ: EMP-20260812205530-1234
     */
    public String generateEmployeeCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomSuffix = String.valueOf((int) (Math.random() * 10000));
        return "EMP-" + timestamp + "-" + randomSuffix;
    }

    /**
     * Sinh mã nhân viên theo thứ tự tăng dần (dùng cho dữ liệu in-memory ở Lab 3).
     * Ví dụ: EMP001, EMP002...
     */
    public String generateEmployeeCode(long sequence) {
        return "EMP" + String.format("%04d", sequence);
    }

    /**
     * Chuẩn hóa email: bỏ khoảng trắng, chuyển về chữ thường.
     */
    public String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}