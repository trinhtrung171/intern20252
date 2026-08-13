package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.DepartmentStatistic;
import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Module 4 - Lab 4 + Module 7 - Lab 7 + Module 8 - Lab 8.
 * <p>
 * Lớp service xử lý toàn bộ nghiệp vụ nhân viên kết nối database thật (Spring Data JPA):
 * CRUD đầy đủ + tìm kiếm theo tên/phòng ban.
 * <p>
 * - Module 7: ghi log (SLF4J) cho mọi thao tác thêm / sửa / xóa nhân viên.
 * - Module 8: @Cacheable cho thống kê tổng số nhân viên (cache 1 phút).
 * - Module 2: inject UtilityService và ModelMapper qua Constructor Injection (DI).
 */
@Service
@Transactional
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UtilityService utilityService;
    private final ModelMapper modelMapper;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           UtilityService utilityService,
                           ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.utilityService = utilityService;
        this.modelMapper = modelMapper;
    }

    /**
     * Lấy toàn bộ nhân viên, hỗ trợ lọc theo tên và/hoặc phòng ban (Module 4 - tìm kiếm).
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(String name, Long departmentId) {
        List<Employee> employees;
        boolean hasName = name != null && !name.isBlank();
        boolean hasDepartment = departmentId != null;

        if (hasName && hasDepartment) {
            employees = employeeRepository.findByNameContainingIgnoreCaseAndDepartmentId(name.trim(), departmentId);
        } else if (hasName) {
            employees = employeeRepository.findByNameContainingIgnoreCase(name.trim());
        } else if (hasDepartment) {
            employees = employeeRepository.findByDepartmentId(departmentId);
        } else {
            employees = employeeRepository.findAll();
        }
        return employees.stream().map(EmployeeResponse::from).toList();
    }

    /**
     * Lấy nhân viên theo id. Không tìm thấy -> ResourceNotFoundException (HTTP 404 - Module 5).
     */
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(getEmployee(id));
    }

    /**
     * Thêm mới nhân viên: sinh mã tự động (UtilityService - Module 2), chuẩn hóa dữ liệu, ghi log (Module 7).
     */
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = getDepartment(request.getDepartmentId());

        Employee employee = new Employee();
        modelMapper.map(request, employee);
        employee.setCode(utilityService.generateEmployeeCode());
        employee.setName(utilityService.formatName(request.getName()));
        employee.setEmail(utilityService.normalizeEmail(request.getEmail()));
        employee.setDepartment(department);

        Employee saved = employeeRepository.save(employee);
        log.info("CREATE employee: id={}, code={}, name={}, email={}, department={}",
                saved.getId(), saved.getCode(), saved.getName(), saved.getEmail(), department.getName());
        return EmployeeResponse.from(saved);
    }

    /**
     * Cập nhật nhân viên theo id. Ghi log (Module 7).
     */
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        Department department = getDepartment(request.getDepartmentId());

        modelMapper.map(request, employee);
        employee.setName(utilityService.formatName(request.getName()));
        employee.setEmail(utilityService.normalizeEmail(request.getEmail()));
        employee.setDepartment(department);

        Employee saved = employeeRepository.save(employee);
        log.info("UPDATE employee: id={}, code={}, name={}, email={}, department={}",
                saved.getId(), saved.getCode(), saved.getName(), saved.getEmail(), department.getName());
        return EmployeeResponse.from(saved);
    }

    /**
     * Xóa nhân viên theo id. Ghi log (Module 7).
     */
    public void delete(Long id) {
        Employee employee = getEmployee(id);
        employeeRepository.delete(employee);
        log.info("DELETE employee: id={}, code={}, name={}", id, employee.getCode(), employee.getName());
    }

    /**
     * Module 8 - Lab 8: Tổng số nhân viên.
     * @Cacheable("employeeCount"): kết quả được lưu vào cache 1 phút (xem CacheConfig).
     */
    @Cacheable("employeeCount")
    @Transactional(readOnly = true)
    public long count() {
        long count = employeeRepository.count();
        log.info("COUNT employees from database: {}", count);
        return count;
    }

    /**
     * Module 10 - Lab 10: Thống kê số nhân viên theo từng phòng ban (JPQL GROUP BY).
     */
    @Transactional(readOnly = true)
    public List<DepartmentStatistic> countEmployeesByDepartment() {
        List<DepartmentStatistic> statistics = employeeRepository.countEmployeesByDepartment();
        log.info("STATISTICS by department: {}", statistics);
        return statistics;
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    private Department getDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));
    }
}