package com.example.employeemanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Module 1 - Lab 1: REST API Hello World.
 * Endpoint kiểm tra project Spring Boot đã khởi động và hoạt động thành công.
 */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from Employee Management System! (server time: " + LocalDateTime.now() + ")";
    }
}