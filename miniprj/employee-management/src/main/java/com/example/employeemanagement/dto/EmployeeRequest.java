package com.example.employeemanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Module 5 - Lab 5: DTO nhận dữ liệu đầu vào (create/update nhân viên).
 * Chứa các ràng buộc Bean Validation được kiểm tra khi kết hợp @Valid:
 * - @NotBlank/@Size: tên không được để trống, giới hạn độ dài
 * - @Email: email phải đúng định dạng
 * - @NotNull: phòng ban là bắt buộc (khóa ngoại)
 */
public class EmployeeRequest {

    @NotBlank(message = "Tên không được để trống")
    @Size(min = 2, max = 100, message = "Tên phải có từ 2 đến 100 ký tự")
    private String name;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng (ví dụ: abc@example.com)")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    private String email;

    @NotNull(message = "Phòng ban là bắt buộc")
    private Long departmentId;

    public EmployeeRequest() {
    }

    public EmployeeRequest(String name, String email, Long departmentId) {
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }
}