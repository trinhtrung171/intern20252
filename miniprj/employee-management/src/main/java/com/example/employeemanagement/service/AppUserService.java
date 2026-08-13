package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.RegisterRequest;
import com.example.employeemanagement.entity.AppUser;
import com.example.employeemanagement.enums.Role;
import com.example.employeemanagement.exception.UsernameAlreadyExistsException;
import com.example.employeemanagement.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Module 9: Service quản lý tài khoản người dùng.
 * - register: tạo user mới, mật khẩu mã hóa BCrypt, vai trò mặc định USER.
 * - loadUserByUsername: triển khai UserDetailsService để Spring Security
 *   xác thực trong form login và AuthenticationManager (đăng nhập API).
 */
@Service
public class AppUserService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(AppUserService.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Đăng ký tài khoản mới với vai trò USER. Báo lỗi 409 nếu username đã tồn tại.
     */
    @Transactional
    public AppUser register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        AppUser user = new AppUser(username, passwordEncoder.encode(request.getPassword()), Role.USER);
        AppUser saved = appUserRepository.save(user);
        log.info("REGISTER user: id={}, username={}, role={}", saved.getId(), saved.getUsername(), saved.getRole());
        return saved;
    }

    /**
     * Spring Security gọi phương thức này khi xác thực (form login / API login).
     * Trả về trực tiếp entity AppUser (implement UserDetails) làm principal,
     * nên controller có thể cast để lấy thông tin người dùng hiện tại.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + username));
    }
}