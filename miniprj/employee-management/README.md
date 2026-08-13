# Employee Management System - Lộ trình học Spring Boot (Module 1-10)

Dự án thực hành xuyên suốt khóa học Spring Boot. Xây dựng hệ thống quản lý nhân viên
với **Spring Boot + Spring Data JPA + REST API + Thymeleaf + Spring Security + JWT + PostgreSQL**.

## Công nghệ

- Java 17, Spring Boot 3.5.3 (Maven)
- Spring Web, Spring Data JPA, Bean Validation, Thymeleaf
- Spring Security (form login cho web, JWT stateless cho REST API - jjwt 0.13.0)
- Thymeleaf Extras Spring Security 6 (thẻ `sec:authorize` trong template)
- PostgreSQL (môi trường dev/prod riêng biệt qua Profiles)
- Caching (Caffeine), Actuator, Scheduling, SLF4J/Logback
- ModelMapper (map DTO <-> Entity), BCrypt (mã hóa mật khẩu)

## Cấu trúc thư mục

```
src/main/java/com/example/employeemanagement/
├── EmployeeManagementApplication.java   # Entry point (@EnableCaching, @EnableScheduling)
├── config/    # AppConfig (@Bean PasswordEncoder, ModelMapper), CacheConfig (Caffeine 1 phút),
│              # SecurityConfig (2 SecurityFilterChain: /api/** dùng JWT, web dùng form login)
├── controller/# HelloController, EmployeeApiController (REST), EmployeeWebController (MVC),
│              # AuthController (REST đăng ký/đăng nhập), AuthWebController (trang login/register),
│              # StatisticsController (REST thống kê theo phòng ban)
├── dto/       # EmployeeRequest (validation), EmployeeResponse, ApiError,
│              # RegisterRequest, LoginRequest, AuthResponse, UserResponse, DepartmentStatistic
├── entity/    # Employee, Department (quan hệ N-1 qua department_id), AppUser (UserDetails)
├── enums/     # Role (ADMIN, USER)
├── exception/ # ResourceNotFoundException, UsernameAlreadyExistsException, GlobalExceptionHandler
├── init/      # DataInitializer - seed 3 phòng ban + tài khoản admin/user
├── repository/# EmployeeRepository, DepartmentRepository, AppUserRepository (JpaRepository)
├── scheduler/ # SystemScheduler (@Scheduled 30s)
├── security/  # JwtUtil (tạo/verify JWT), JwtAuthenticationFilter (chặn mọi request API)
└── service/   # EmployeeService (JPA + logging + cache), MockEmployeeService (Lab 3),
               # UtilityService, AppUserService (UserDetailsService + đăng ký)
```

## Tương ứng Module - Lab

| Module | Nội dung | Hiện thực |
|--------|----------|-----------|
| 1 | Hello World REST API | `GET /hello` |
| 2 | IoC, @Service, @Bean, DI | `UtilityService`, `AppConfig` (PasswordEncoder, ModelMapper) |
| 3 | REST API cơ bản in-memory | `MockEmployeeService` (dữ liệu giả trong bộ nhớ) |
| 4 | JPA + CRUD + tìm kiếm | `Employee`, `Department`, `EmployeeRepository`, `EmployeeService` |
| 5 | Validation + Exception | `EmployeeRequest` (@NotBlank/@Size/@Email/@NotNull), `GlobalExceptionHandler` |
| 6 | MVC + Thymeleaf | `/employees/list`, `/employees/add`, `/employees/search` |
| 7 | Logging + Profiles | SLF4J log thêm/sửa/xóa; `application-dev.yml`, `application-prod.yml` |
| 8 | Actuator, Caching, Scheduling | `/actuator/*`, `GET /api/employees/count` (cache 1 phút), `SystemScheduler` (30s) |
| 9 | Spring Security + JWT | Đăng ký/đăng nhập, JWT cho REST, phân quyền ADMIN/USER, form login web |
| 10 | Thống kê báo cáo | `@Query` GROUP BY, `GET /api/statistics/by-department`, `/employees/statistics` |

## Tài khoản mặc định (seed tự động)

| Tài khoản | Mật khẩu | Vai trò |
|-----------|----------|---------|
| `admin` | `admin123` | ADMIN - toàn quyền (thêm/sửa/xóa) |
| `user` | `user123` | USER - chỉ xem |

## Yêu cầu chạy

- JDK 17+ và Maven
- PostgreSQL đang chạy trên `localhost:5432` (có thể ghi đè qua `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)

```bash
# Tạo database (nếu chưa có)
createdb employee_management
createdb employee_management_prod

# Chạy với profile dev (mặc định)
mvn spring-boot:run

# Chạy với profile prod
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Chạy test
mvn test
```

App chạy trên cổng 8080. Build jar: `mvn package` rồi `java -jar target/employee-management-0.0.1-SNAPSHOT.jar`.

## REST API

> Module 9: mọi endpoint `/api/**` yêu cầu **JWT** (`Authorization: Bearer <token>`) trừ
> `/api/auth/register` và `/api/auth/login`. Các thao tác thêm/sửa/xóa nhân viên chỉ ADMIN.

| Method | Đường dẫn | Mô tả | Mã lỗi |
|--------|-----------|-------|--------|
| GET | `/hello` | Kiểm tra ứng dụng hoạt động (public) | - |
| POST | `/api/auth/register` | Đăng ký (JSON: `{username, password}`) | 400 sai dữ liệu, 409 trùng username |
| POST | `/api/auth/login` | Đăng nhập -> trả `{token, username, role}` | 401 sai tài khoản |
| GET | `/api/employees` | Toàn bộ nhân viên; lọc: `?name=`, `?departmentId=` | - |
| GET | `/api/employees/{id}` | Chi tiết nhân viên | 404 |
| GET | `/api/employees/count` | Tổng số nhân viên (cache 1 phút) | - |
| POST | `/api/employees` | Thêm mới (JSON: `{name, email, departmentId}`) - ADMIN | 400, 404, 409 |
| PUT | `/api/employees/{id}` | Cập nhật - ADMIN | 400, 404 |
| DELETE | `/api/employees/{id}` | Xóa - ADMIN | 404 |
| GET | `/api/statistics/by-department` | Số nhân viên theo từng phòng ban (GROUP BY) | - |

Ví dụ luồng đăng ký -> đăng nhập -> gọi API:

```bash
curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"username":"an","password":"123456"}'

TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")

curl localhost:8080/api/employees -H "Authorization: Bearer $TOKEN"
```

## Giao diện web (Module 6 + 9 + 10)

- `GET /login` - trang đăng nhập (form, có CSRF token)
- `GET /register` - trang đăng ký tài khoản
- `GET /employees/list` - danh sách nhân viên (cần đăng nhập; USER không thấy nút thêm)
- `GET/POST /employees/add` - thêm mới (chỉ ADMIN, bảo vệ bằng `@PreAuthorize`)
- `GET /employees/search?name=&departmentId=` - tìm kiếm
- `GET /employees/statistics` - bảng thống kê số nhân viên theo phòng ban
- Nút **Đăng xuất** ở navbar (POST `/logout`)

## Actuator (Module 8)

- `GET /actuator/health` - trạng thái ứng dụng
- `GET /actuator/metrics` - số liệu vận hành (cpu, memory, cache...)

## Ghi chú học tập

- **Schema database** tự tạo qua `ddl-auto: update` khi chạy lần đầu; dữ liệu mẫu
  (3 phòng ban IT/HR/Finance, tài khoản admin/user) được seed tự động nếu chưa có.
- **Hai chuỗi bảo mật** trong `SecurityConfig`: chuỗi `/api/**` stateless (CSRF tắt,
  JWT qua `JwtAuthenticationFilter`, trả 401/403 JSON), chuỗi web dùng form login + session
  + CSRF (form có hidden input `_csrf`).
- **Phân quyền**: `@PreAuthorize("hasRole('ADMIN')")` trên POST/PUT/DELETE API và
  `/employees/add`; USER gọi sẽ nhận 403 (REST) hoặc trang 403 (web).
- **JWT**: secret Base64 cấu hình ở `app.jwt.secret` (env `APP_JWT_SECRET`), hết hạn
  24h (`app.jwt.expiration-ms`); token chứa `sub` (username) và claim `role`.
- **Thống kê (Module 10)**: JPQL constructor expression với `GROUP BY department.name
  ORDER BY department.name`, trả `DepartmentStatistic(departmentName, employeeCount)`.
