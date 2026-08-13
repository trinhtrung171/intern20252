package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Module 6 - Lab 6: Giao diện web (MVC + Thymeleaf).
 * Controller kết hợp Model để truyền dữ liệu ra View, xử lý liên kết dữ liệu
 * (Data Binding) và biểu mẫu (Form Handling) cho các trang:
 * - /employees/list   : danh sách nhân viên từ database
 * - /employees/add    : biểu mẫu thêm mới nhân viên
 * - /employees/search : tìm kiếm theo tên/phòng ban, hiển thị kết quả ngay trên trang
 * - /employees/statistics (Module 10): báo cáo số nhân viên theo phòng ban
 */
@Controller
public class EmployeeWebController {

    private final EmployeeService employeeService;
    private final DepartmentRepository departmentRepository;

    public EmployeeWebController(EmployeeService employeeService, DepartmentRepository departmentRepository) {
        this.employeeService = employeeService;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/employees/list";
    }

    @GetMapping("/employees/list")
    public String list(Model model) {
        model.addAttribute("employees", employeeService.findAll(null, null));
        model.addAttribute("total", employeeService.count());
        return "employees/list";
    }

    /** Module 9: Chỉ ADMIN mới được mở form thêm nhân viên. */
    @GetMapping("/employees/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new EmployeeRequest());
        model.addAttribute("departments", findAllDepartments());
        return "employees/add";
    }

    /** Module 9: Chỉ ADMIN mới được lưu nhân viên mới (form web). */
    @PostMapping("/employees/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addEmployee(@Valid @ModelAttribute("employee") EmployeeRequest request,
                              BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", findAllDepartments());
            return "employees/add";
        }
        employeeService.create(request);
        return "redirect:/employees/list";
    }

    @GetMapping("/employees/search")
    public String search(@RequestParam(required = false) String name,
                         @RequestParam(required = false) Long departmentId,
                         Model model) {
        List<EmployeeResponse> results = employeeService.findAll(name, departmentId);
        model.addAttribute("results", results);
        model.addAttribute("searchName", name);
        model.addAttribute("searchDepartmentId", departmentId);
        model.addAttribute("departments", findAllDepartments());
        model.addAttribute("hasSearched", name != null && !name.isBlank() || departmentId != null);
        return "employees/search";
    }

    /**
     * Module 10 - Lab 10: Trang thống kê số nhân viên theo phòng ban.
     */
    @GetMapping("/employees/statistics")
    public String statistics(Model model) {
        model.addAttribute("statistics", employeeService.countEmployeesByDepartment());
        model.addAttribute("total", employeeService.count());
        return "employees/statistics";
    }

    private List<Department> findAllDepartments() {
        return departmentRepository.findAllByOrderByNameAsc();
    }
}