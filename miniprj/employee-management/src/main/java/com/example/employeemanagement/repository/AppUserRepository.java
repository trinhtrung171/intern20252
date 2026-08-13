package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Module 9: Repository cho bảng app_user.
 * JpaRepository cung cấp sẵn save(), findById(), findAll(), deleteById()...
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}