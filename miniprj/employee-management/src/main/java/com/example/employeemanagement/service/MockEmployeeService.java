package com.example.employeemanagement.service;

import com.example.employeemanagement.service.UtilityService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Module 3 - Lab 3: MockEmployeeService.
 * Lưu trữ dữ liệu nhân viên trên bộ nhớ (in-memory) bằng Map để minh họa REST API
 * trước khi kết nối database thật ở Module 4.
 * <p>
 * Đây cũng là nơi minh họa Dependency Injection: inject UtilityService (Module 2)
 * qua Constructor Injection để tự động sinh mã nhân viên.
 */
@Service
public class MockEmployeeService {

    private final Map<Long, Employee> store = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final UtilityService utilityService;

    public MockEmployeeService(UtilityService utilityService) {
        this.utilityService = utilityService;
        seedData();
    }

    public List<Employee> findAll() {
        return new ArrayList<>(store.values());
    }

    public Employee save(String name, String email, Long departmentId) {
        long id = idGenerator.getAndIncrement();
        Employee employee = new Employee(
                id,
                utilityService.generateEmployeeCode(id),
                utilityService.formatName(name),
                utilityService.normalizeEmail(email),
                departmentId
        );
        store.put(id, employee);
        return employee;
    }

    private void seedData() {
        save("Nguyen Van An", "an.nguyen@example.com", 1L);
        save("Tran Thi Binh", "binh.tran@example.com", 2L);
        save("Le Van Cuong", "cuong.le@example.com", 1L);
    }

    /**
     * POJO nhân viên dùng cho dữ liệu in-memory (chưa phải JPA Entity - Lab 4).
     */
    public record Employee(Long id, String code, String name, String email, Long departmentId) {
    }
}