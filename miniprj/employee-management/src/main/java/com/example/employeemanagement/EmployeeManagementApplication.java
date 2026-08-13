package com.example.employeemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point của Employee Management System.
 * <p>
 * Module 1: @SpringBootApplication gồm 3 annotation gộp lại:
 * - @SpringBootConfiguration: đánh dấu class cấu hình chính
 * - @EnableAutoConfiguration: kích hoạt cơ chế Auto Configuration
 * - @ComponentScan: quét toàn bộ class trong package cha để đăng ký Bean
 * <p>
 * Module 8: @EnableCaching bật cơ chế cache, @EnableScheduling bật tác vụ lập lịch.
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
public class EmployeeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
    }
}