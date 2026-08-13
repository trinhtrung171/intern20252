# Báo cáo Module 9-10: Spring Security + JWT + Thống kê

## 1. Module 9 - Spring Security & JWT

### 1.1 Mục tiêu
- Đăng ký / đăng nhập tài khoản (REST + web)
- Bảo vệ REST API `/api/**` bằng **JWT** (stateless, không dùng session)
- Bảo vệ trang web bằng **form login** (session)
- Phân quyền **ADMIN / USER**

### 1.2 Kiến trúc bảo mật

```
                          ┌──────────────────────────────────────┐
                          │          SecurityConfig             │
                          │  (2 SecurityFilterChain beans)      │
 ┌──────────┐             ├──────────────────┬───────────────────┤
 │  Request │             │  /api/**          │  Web (HTML)       │
 └────┬─────┘             │  - CSRF off       │  - CSRF on        │
      │                   │  - STATELESS      │  - formLogin      │
      ▼                   │  - JwtAuthenticationFilter ──┐       │
 ┌──────────────┐         │  - 401/403 JSON   │  - /login /register│
 │JwtAuthenticationFilter │                  │    /hello permitAll│
 │  parse Bearer token    │                  └───────────────────┘
 │  load AppUser          │
 │  set Authentication    │
 └──────┬───────────────┘
        ▼
 JwtUtil (jjwt 0.13.0): tạo/verify HS256, sub=username, claim role, hết hạn 24h
```

### 1.3 Các thành phần chính

| Thành phần | Vai trò |
|---|---|
| `AppUser` | Entity implement `UserDetails` (principal trực tiếp là entity) |
| `Role` (enum) | `ADMIN`, `USER` |
| `AppUserRepository` | `findByUsername`, `existsByUsername` |
| `AppUserService` | `UserDetailsService` + `register()` (BCrypt, role mặc định USER, 409 trùng) |
| `JwtUtil` | Tạo token, verify, đọc username/role |
| `JwtAuthenticationFilter` | `OncePerRequestFilter` gắn vào chuỗi `/api/**` |
| `SecurityConfig` | 2 `SecurityFilterChain`, `AuthenticationManager` bean, handler 401/403 JSON |
| `AuthController` | REST: `POST /api/auth/register` (201/400/409), `POST /api/auth/login` (200/401) |
| `AuthWebController` | Web: `GET/POST /login`, `GET/POST /register` (CSRF + validation + thông báo) |
| `@PreAuthorize` | `hasRole('ADMIN')` trên POST/PUT/DELETE `/api/employees` và `/employees/add` |

### 1.4 Kết quả kiểm thử
- `JwtUtilTest` (4 test): token hợp lệ/sai username/token rác/token hết hạn
- `SecurityIntegrationTest` (9 test trên PostgreSQL thật): đăng ký 201, trùng 409, đăng nhập đúng/sai, USER đọc 200, USER thêm 403, chưa đăng nhập 401, token rác 401, thống kê 200, web login bảo vệ `/employees/list` (302 về `/login`)
- Tổng bộ test: **53 test, 0 failure** (BUILD SUCCESS)

### 1.5 Lưu ý khi triển khai
- Thứ tự validation trước `@PreAuthorize`: request body sai (400) được trả trước khi kiểm tra vai trò (403) vì `@Valid` chạy ở bước resolve arguments
- `AccessDeniedException` (từ `@PreAuthorize`) không bị entry point bắt -> phải thêm handler 403 trong `GlobalExceptionHandler`
- Form web phải có hidden input `_csrf`, nếu không POST `/login`, `/register`, `/logout` trả 403
- `@WebMvcTest` (slice test) cần `@MockBean JwtUtil` + `AppUserRepository` vì `JwtAuthenticationFilter` tự động được đăng ký

## 2. Module 10 - Thống kê theo phòng ban

### 2.1 Hiện thực
- `EmployeeRepository.countEmployeesByDepartment()`:
  ```java
  @Query("SELECT new com.example.employeemanagement.dto.DepartmentStatistic(d.name, COUNT(e)) " +
         "FROM Employee e RIGHT JOIN e.department d GROUP BY d.name ORDER BY d.name")
  List<DepartmentStatistic> countEmployeesByDepartment();
  ```
- `DepartmentStatistic` (record DTO): `departmentName`, `employeeCount` — dùng constructor expression
- `StatisticsController`: `GET /api/statistics/by-department` (mọi user authenticated)
- Trang web `GET /employees/statistics` + template `statistics.html` (bảng, navbar link "Thống kê")

### 2.2 Kết quả
- API trả `[{"departmentName":"Finance","employeeCount":1}, ...]`
- Trang web hiển thị bảng Số nhân viên theo phòng ban
- Test: `countEmployeesByDepartment_groupsByDepartmentName` (HR 1, IT 2)
- `RIGHT JOIN` đảm bảo phòng ban chưa có nhân viên vẫn xuất hiện (count 0)

## 3. Smoke test tổng thể (đã chạy thành công)

| # | Thao tác | Kết quả |
|---|---|---|
| 1 | `GET /hello` chưa đăng nhập | 200 |
| 2 | `GET /api/employees` không token | 401 JSON |
| 3 | `POST /api/auth/register` hợp lệ | 201 (UserResponse, không lộ password) |
| 4 | Register trùng username | 409 |
| 5 | Login `user/user123` | 200 + token |
| 6 | USER `GET /api/employees` | 200 |
| 7 | USER `POST /api/employees` (body hợp lệ) | 403 |
| 8 | ADMIN `POST /api/employees` | 201 |
| 9 | USER `DELETE /api/employees/{id}` | 403 |
| 10 | Token rác | 401 |
| 11 | `GET /api/statistics/by-department` | 200 GROUP BY |
| 12 | Web login admin (kèm CSRF) | 302 -> `/employees/list`, session OK |
| 13 | Login sai mật khẩu | 302 -> `/login?error` |
| 14 | `/employees/statistics` (đã đăng nhập) | 200, bảng IT 2 / HR 1 / Finance 1 |
| 15 | USER xem list | Không hiển thị nút "Thêm nhân viên" |
| 16 | USER `POST /employees/add` | 403 |
| 17 | Logout (CSRF) | 302 -> `/login?logout`, sau đó list bị chặn 302 |
| 18 | `GET /actuator/health` | `{"status":"UP"}` |
