package com.example.employeemanagement.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Module 9 + Module 10: Test tích hợp BẢO MẬT (chạy trên PostgreSQL thật).
 * Kiểm tra luồng: đăng ký -> đăng nhập -> lấy JWT -> gọi API theo vai trò,
 * phân quyền ADMIN/USER (403), chặn chưa đăng nhập (401) và API thống kê (Module 10).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MockMvc mockMvc;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String USER_USERNAME = "user";
    private static final String USER_PASSWORD = "user123";

    private String login(String username, String password) {
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login",
                Map.of("username", username, "password", password), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return (String) response.getBody().get("token");
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    @Test
    void unauthenticatedApiRequest_returns401() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/employees", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).containsEntry("status", 401);
    }

    @Test
    void login_withWrongPassword_returns401() {
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login",
                Map.of("username", USER_USERNAME, "password", "sai-mat-khau"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody().get("message")).isNotNull();
    }

    @Test
    void login_withDefaultUser_returnsJwtToken() {
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login",
                Map.of("username", USER_USERNAME, "password", USER_PASSWORD), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((String) response.getBody().get("token")).isNotBlank();
        assertThat(response.getBody()).containsEntry("username", USER_USERNAME);
        assertThat(response.getBody()).containsEntry("role", "USER");
    }

    @Test
    void register_newUserAndDuplicate_createdThen409() {
        String username = "it_user_" + System.nanoTime();
        ResponseEntity<Map> created = restTemplate.postForEntity("/api/auth/register",
                Map.of("username", username, "password", "matkhau123"), Map.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).containsEntry("username", username);
        assertThat(created.getBody()).containsEntry("role", "USER");
        // Tuyệt đối không được trả password ra ngoài
        assertThat(created.getBody()).doesNotContainKey("password");

        ResponseEntity<Map> duplicate = restTemplate.postForEntity("/api/auth/register",
                Map.of("username", username, "password", "matkhau123"), Map.class);
        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void userRole_canReadButCannotCreate() {
        String userToken = login(USER_USERNAME, USER_PASSWORD);

        ResponseEntity<Map[]> list = restTemplate.exchange("/api/employees", HttpMethod.GET,
                new HttpEntity<>(bearerHeaders(userToken)), Map[].class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map<String, Object> body = Map.of(
                "name", "User Tao Toi", "email", "user_" + System.nanoTime() + "@example.com", "departmentId", 1);
        ResponseEntity<Map> create = restTemplate.exchange(
                "/api/employees", HttpMethod.POST,
                new HttpEntity<>(body, bearerHeaders(userToken)), Map.class);
        assertThat(create.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void adminRole_canCreateAndDeleteEmployee() {
        String adminToken = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        String uniqueEmail = "admin_" + System.nanoTime() + "@example.com";

        Map<String, Object> body = Map.of(
                "name", "Admin Tao Toi", "email", uniqueEmail, "departmentId", 1);
        ResponseEntity<Map> create = restTemplate.exchange(
                "/api/employees", HttpMethod.POST,
                new HttpEntity<>(body, bearerHeaders(adminToken)), Map.class);
        assertThat(create.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer newId = (Integer) create.getBody().get("id");

        ResponseEntity<Void> delete = restTemplate.exchange(
                "/api/employees/" + newId, HttpMethod.DELETE,
                new HttpEntity<>(bearerHeaders(adminToken)), Void.class);
        assertThat(delete.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void statisticsApi_requiresAuthAndReturnsDepartmentStats() {
        ResponseEntity<Map> unauthenticated = restTemplate.getForEntity("/api/statistics/by-department", Map.class);
        assertThat(unauthenticated.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        String userToken = login(USER_USERNAME, USER_PASSWORD);
        ResponseEntity<Map[]> response = restTemplate.exchange(
                "/api/statistics/by-department", HttpMethod.GET,
                new HttpEntity<>(bearerHeaders(userToken)), Map[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        for (Map stat : response.getBody()) {
            assertThat(stat.get("departmentName")).isNotNull();
            assertThat(stat.get("employeeCount")).isNotNull();
        }
    }

    @Test
    void webLoginPage_publicButEmployeePagesProtected() throws Exception {
        ResponseEntity<String> loginPage = restTemplate.getForEntity("/login", String.class);
        assertThat(loginPage.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> registerPage = restTemplate.getForEntity("/register", String.class);
        assertThat(registerPage.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Chưa đăng nhập -> chuyển hướng về trang login (302).
        // Dùng MockMvc vì TestRestTemplate tự động follow redirect nên không thấy 302.
        mockMvc.perform(get("/employees/list"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void register_withInvalidData_returns400() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/auth/register", HttpMethod.POST,
                new HttpEntity<>("{\"username\":\"abc\",\"password\":\"123\"}", headers), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}