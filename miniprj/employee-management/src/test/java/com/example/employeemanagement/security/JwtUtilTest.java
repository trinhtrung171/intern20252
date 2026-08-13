package com.example.employeemanagement.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Module 9: Test JwtUtil - tạo token, trích xuất username/role, kiểm tra hiệu lực.
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        // Secret Base64 >= 32 bytes, khớp với secret trong application.yml
        jwtUtil = new JwtUtil(
                "RW1wbG95ZWVNYW5hZ2VtZW50Snd0U2VjcmV0S2V5Rm9yTGVhcm5pbmdQcm9qZWN0MjAyNkludGVybmFsRGV2",
                86400000);
    }

    @Test
    void generateToken_extractUsernameAndRole() {
        String token = jwtUtil.generateToken("admin", "ADMIN");

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("admin");
        assertThat(jwtUtil.extractRole(token)).isEqualTo("ADMIN");
        assertThat(jwtUtil.isTokenValid(token, "admin")).isTrue();
    }

    @Test
    void isTokenValid_withWrongUsername_isFalse() {
        String token = jwtUtil.generateToken("admin", "ADMIN");

        assertThat(jwtUtil.isTokenValid(token, "user")).isFalse();
    }

    @Test
    void extractUsername_invalidToken_returnsNull() {
        assertThat(jwtUtil.extractUsername("token.khong.hop-le")).isNull();
        assertThat(jwtUtil.extractUsername("")).isNull();
        assertThat(jwtUtil.extractUsername("abc")).isNull();
    }

    @Test
    void isTokenValid_expiredToken_isFalse() {
        // expiration-ms âm -> token sinh ra đã hết hạn ngay
        JwtUtil expiredUtil = new JwtUtil(
                "RW1wbG95ZWVNYW5hZ2VtZW50Snd0U2VjcmV0S2V5Rm9yTGVhcm5pbmdQcm9qZWN0MjAyNkludGVybmFsRGV2",
                -1000);
        String token = expiredUtil.generateToken("user", "USER");

        assertThat(expiredUtil.isTokenValid(token, "user")).isFalse();
        assertThat(jwtUtil.isTokenValid(token, "user")).isFalse();
    }
}