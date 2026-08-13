package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Module 4 - Lab 4: Repository Department.
 * Kế thừa JpaRepository để có sẵn các thao tác CRUD mà không cần viết SQL.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findAllByOrderByNameAsc();
}