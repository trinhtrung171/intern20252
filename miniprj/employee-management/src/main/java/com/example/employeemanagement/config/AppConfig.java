package com.example.employeemanagement.config;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.entity.Employee;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Module 2 - Lab 2: Định nghĩa Bean thủ công bằng @Bean trong class @Configuration.
 * Các Bean này được đăng ký vào IoC Container và sẵn sàng để DI vào nơi khác.
 */
@Configuration
public class AppConfig {

    /**
     * PasswordEncoder dùng BCrypt để mã hóa mật khẩu.
     * (Sẽ được dùng cho tính năng đăng ký/đăng nhập ở Module 9)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * ModelMapper dùng để map DTO <-> Entity, tránh code mapping thủ công lặp lại.
     * MatchingStrategies.STRICT: chỉ map khi tên property khớp chính xác (name -> name,
     * email -> email), ngăn chặn implied mapping gán nhầm departmentId vào id.
     * Các field còn lại (id, code, department) do service tự xử lý.
     */
    @Bean
    public ModelMapper modelMapper() {
        return configuredModelMapper();
    }

    public static ModelMapper configuredModelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return mapper;
    }
}