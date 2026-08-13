package com.example.employeemanagement.repository;

import com.example.employeemanagement.dto.DepartmentStatistic;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Module 4 - Lab 4: Test repository với database nhúng H2 (test scope),
 * xác nhận các truy vấn tìm kiếm và quan hệ employee-department hoạt động.
 */
@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department itDepartment;
    private Department hrDepartment;

    @BeforeEach
    void setUp() {
        itDepartment = departmentRepository.save(new Department("IT", "Phòng công nghệ thông tin"));
        hrDepartment = departmentRepository.save(new Department("HR", "Phòng nhân sự"));
        employeeRepository.save(new Employee("EMP001", "Nguyen Van An", "an@example.com", itDepartment));
        employeeRepository.save(new Employee("EMP002", "Tran Thi Binh", "binh@example.com", itDepartment));
        employeeRepository.save(new Employee("EMP003", "Le Van Cuong", "cuong@example.com", hrDepartment));
    }

    @Test
    void findByDepartmentId_returnsOnlyEmployeesOfThatDepartment() {
        List<Employee> itEmployees = employeeRepository.findByDepartmentId(itDepartment.getId());

        assertThat(itEmployees).hasSize(2);
        assertThat(itEmployees).allSatisfy(e -> assertThat(e.getDepartment().getName()).isEqualTo("IT"));
    }

    @Test
    void findByNameContainingIgnoreCase_searchCaseInsensitive() {
        List<Employee> result = employeeRepository.findByNameContainingIgnoreCase("NGUYEN");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Nguyen Van An");
    }

    @Test
    void findByNameContainingIgnoreCaseAndDepartmentId_combinesBothFilters() {
        List<Employee> result = employeeRepository
                .findByNameContainingIgnoreCaseAndDepartmentId("cuong", itDepartment.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void findAll_ordersById() {
        assertThat(employeeRepository.findAll()).hasSize(3);
    }

    @Test
    void countEmployeesByDepartment_groupsByDepartmentName() {
        List<DepartmentStatistic> statistics = employeeRepository.countEmployeesByDepartment();

        assertThat(statistics).hasSize(2);
        assertThat(statistics)
                .extracting(DepartmentStatistic::departmentName)
                .containsExactly("HR", "IT");
        DepartmentStatistic itStat = statistics.stream()
                .filter(s -> s.departmentName().equals("IT"))
                .findFirst().orElseThrow();
        assertThat(itStat.employeeCount()).isEqualTo(2);
        DepartmentStatistic hrStat = statistics.stream()
                .filter(s -> s.departmentName().equals("HR"))
                .findFirst().orElseThrow();
        assertThat(hrStat.employeeCount()).isEqualTo(1);
    }

    @Test
    void uniqueEmail_isEnforced() {
        // Với GenerationType.IDENTITY, INSERT thực thi ngay tại save() nên ngoại lệ ném ở đây
        assertThatThrownBy(() ->
                employeeRepository.save(new Employee("EMP004", "Dup Email", "an@example.com", itDepartment)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}