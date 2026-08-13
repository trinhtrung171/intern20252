package com.example.employeemanagement.init;

import com.example.employeemanagement.entity.AppUser;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.enums.Role;
import com.example.employeemanagement.repository.AppUserRepository;
import com.example.employeemanagement.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Module 4 - Lab 4 + Module 9: Tạo dữ liệu khởi tạo (seed data).
 * Chạy một lần khi ứng dụng khởi động:
 * - Tạo 3 phòng ban mặc định nếu database chưa có dữ liệu (Module 4).
 * - Tạo tài khoản mặc định nếu bảng app_user rỗng (Module 9):
 *   admin / admin123 (ADMIN - toàn quyền), user / user123 (USER - chỉ xem).
 * Mật khẩu đã mã hóa BCrypt qua PasswordEncoder.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(DepartmentRepository departmentRepository,
                           AppUserRepository appUserRepository,
                           PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (departmentRepository.count() == 0) {
            departmentRepository.save(new Department("IT", "Phòng công nghệ thông tin"));
            departmentRepository.save(new Department("HR", "Phòng nhân sự"));
            departmentRepository.save(new Department("Finance", "Phòng tài chính - kế toán"));
            log.info("Seeded 3 default departments: IT, HR, Finance");
        }

        if (appUserRepository.count() == 0) {
            appUserRepository.save(new AppUser("admin", passwordEncoder.encode("admin123"), Role.ADMIN));
            appUserRepository.save(new AppUser("user", passwordEncoder.encode("user123"), Role.USER));
            log.info("Seeded 2 default users: admin/admin123 (ADMIN), user/user123 (USER)");
        }
    }
}