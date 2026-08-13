package com.example.employeemanagement.repository;

import com.example.employeemanagement.dto.DepartmentStatistic;
import com.example.employeemanagement.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Module 4 - Lab 4 + Module 10.
 * <p>
 * - Module 4: derived queries (tự sinh câu SQL từ tên phương thức) tìm kiếm theo tên/phòng ban.
 * - Module 10: @Query JPQL với GROUP BY thống kê số nhân viên theo phòng ban.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByNameContainingIgnoreCase(String name);

    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByNameContainingIgnoreCaseAndDepartmentId(String name, Long departmentId);

    /**
     * Module 10 - Lab 10: Thống kê số nhân viên theo từng phòng ban.
     * JPQL join employee -> department, nhóm theo tên phòng ban, sắp xếp theo tên.
     */
    @Query("SELECT new com.example.employeemanagement.dto.DepartmentStatistic(d.name, COUNT(e)) "
            + "FROM Employee e JOIN e.department d GROUP BY d.name ORDER BY d.name")
    List<DepartmentStatistic> countEmployeesByDepartment();
}