# Tài liệu hướng dẫn chi tiết – Server E-commerce Admin API

Tài liệu mô tả cách server Spring Boot hoạt động: kiến trúc, bảo mật, API, cấu hình và luồng xử lý.

---

## 1. Tổng quan

- **Tên ứng dụng:** `ecommerce-admin-api`
- **Công nghệ:** Spring Boot 3.3.x, Java 21
- **Chức năng:** REST API cho web bán hàng: đăng ký/đăng nhập, sản phẩm, giỏ hàng, đơn hàng, bình luận; kèm khu vực quản trị (admin) cho danh mục, sản phẩm, đơn hàng, người dùng, thống kê.

Server **stateless**: không dùng session, xác thực bằng **JWT** gửi trong header `Authorization: Bearer <token>`.

---

## 2. Kiến trúc & Công nghệ

### 2.1 Stack chính

| Thành phần | Công nghệ |
|------------|-----------|
| Framework | Spring Boot 3.3.5 |
| Java | 21 |
| Security | Spring Security 6 + JWT (jjwt) |
| Data | Spring Data JPA, Hibernate |
| Database | H2 (mặc định, in-memory) hoặc MySQL (profile `mysql`) |
| API docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Build | Maven |

### 2.2 Kiến trúc phân lớp

```
Request → Security Filter (JWT) → DispatcherServlet
    → Controller → Service → Repository → Database
    → DTO / Entity
Response ← Controller ← Service ← GlobalExceptionHandler
```

- **Controller:** Nhận HTTP request, gọi service, trả về DTO bọc trong `ApiResponse<T>`.
- **Service:** Nghiệp vụ (auth, cart, order, v.v.), gọi repository và xử lý dữ liệu.
- **Repository:** JPA repository, truy cập database.
- **Entity:** Model ánh xạ bảng DB.
- **DTO:** Request/Response cho API, tách biệt với entity.
- **Security:** JWT filter xác thực mỗi request; Spring Security áp dụng quyền theo URL và `@PreAuthorize`.

---

## 3. Cấu trúc thư mục mã nguồn

```
server/src/main/java/com/novawear/ecommerce_admin_api/
├── EcommerceAdminApiApplication.java   # Entry point
├── config/                              # Cấu hình
│   ├── SecurityConfig.java              # CORS, quyền URL, JWT filter, BCrypt
│   └── DataSeeder.java                 # Seed roles, admin/user, categories, products (H2)
├── controller/                          # REST API
│   ├── AuthController.java             # POST /api/auth/register, /login
│   ├── CartController.java             # /api/cart
│   ├── CategoryController.java         # GET /api/categories (public)
│   ├── CommentController.java          # /api/products/{id}/comments
│   ├── OrderController.java            # /api/orders (user)
│   ├── ProductController.java          # GET /api/products (public)
│   └── admin/                          # Admin APIs (role ADMIN)
│       ├── AdminCategoryController.java
│       ├── AdminCommentController.java
│       ├── AdminOrderController.java
│       ├── AdminProductController.java
│       ├── AdminStatsController.java
│       └── AdminUserController.java
├── dto/                                 # Request/Response objects
├── entity/                              # JPA entities (User, Role, Product, Order, ...)
├── exception/
│   ├── GlobalExceptionHandler.java      # Xử lý validation, 401, 404, runtime
│   └── ResourceNotFoundException.java
├── repository/                         # Spring Data JPA repositories
├── security/
│   ├── JwtAuthenticationFilter.java   # Đọc JWT từ header, set SecurityContext
│   ├── JwtTokenProvider.java           # Tạo/validate JWT, lấy userId
│   ├── CustomUserDetailsService.java   # loadUserByUsername(email), loadUserById(id)
│   └── UserPrincipal.java             # UserDetails chứa id, email, roles
├── service/                             # Business logic
└── util/
    ├── AuthUtil.java                   # getCurrentUserId(), getCurrentUser()
    └── SlugUtil.java                   # Tạo slug cho category
```

---

## 4. Bảo mật và xác thực

### 4.1 Luồng xử lý request (Security)

1. **CORS:** `SecurityConfig` cấu hình `allowed-origins` từ `app.cors.allowed-origins` (frontend).
2. **CSRF:** Tắt (API stateless, dùng JWT).
3. **Session:** `STATELESS` – không tạo session.
4. **JwtAuthenticationFilter** (chạy trước `UsernamePasswordAuthenticationFilter`):
   - Đọc header `Authorization: Bearer <token>`.
   - Nếu có token và hợp lệ: parse JWT → lấy `userId` → `CustomUserDetailsService.loadUserById(userId)` → set `Authentication` vào `SecurityContextHolder`.
   - Nếu không có / không hợp lệ: không set; request vẫn đi tiếp, quyền do `authorizeHttpRequests` quyết định.

### 4.2 Phân quyền theo URL

| Nhóm | URL pattern | Quyền |
|------|--------------|--------|
| Public | `POST /api/auth/**` | Cho phép tất cả |
| Public | `GET /api/categories` | Cho phép tất cả |
| Public | `GET /api/products`, `GET /api/products/**` | Cho phép tất cả |
| Public | `GET /api/products/*/comments` | Cho phép tất cả |
| Public | Swagger, H2 console, actuator | Cho phép tất cả |
| Admin | `/api/admin/**` | Chỉ role `ADMIN` |
| User | `/api/orders/**`, `/api/cart/**` | Đã đăng nhập (bất kỳ role) |
| User | `POST /api/products/*/comments`, `DELETE /api/products/*/comments/*` | Đã đăng nhập |
| Còn lại | `anyRequest()` | Đã đăng nhập |

Admin controller dùng thêm `@PreAuthorize("hasRole('ADMIN')")` để đảm bảo chỉ ADMIN gọi được.

### 4.3 JWT

- **Cấu hình:** `jwt.secret`, `jwt.expiration-ms` (trong `application.yml`).
- **Nội dung token:** subject = `userId`, claim `email`, `iat`, `exp`.
- **Tạo token:** Sau login/register thành công, `JwtTokenProvider.generateToken()` trả chuỗi JWT; client lưu và gửi kèm mọi request cần xác thực.
- **Kiểm tra:** `JwtTokenProvider.validateToken()`; lấy userId bằng `getUserIdFromToken()`.

### 4.4 Mật khẩu

- Mã hóa bằng **BCrypt** (`PasswordEncoder` bean trong `SecurityConfig`).
- Register/Login so sánh mật khẩu qua `AuthenticationManager` (DaoAuthenticationProvider + UserDetailsService).

---

## 5. Luồng nghiệp vụ chính

### 5.1 Đăng ký (Register)

1. Client: `POST /api/auth/register` với body (fullName, email, password, phone).
2. `AuthController` gọi `AuthService.register()`.
3. Service: kiểm tra email chưa tồn tại → lấy role USER → mã hóa password (BCrypt) → tạo `User` + gán role → lưu DB → tạo JWT → trả `AuthResponse` (token, type, id, email, fullName, roles).

### 5.2 Đăng nhập (Login)

1. Client: `POST /api/auth/login` với body (email, password).
2. `AuthController` gọi `AuthService.login()`.
3. Service: `AuthenticationManager.authenticate(UsernamePasswordAuthenticationToken(email, password))` → CustomUserDetailsService load user theo email, so sánh password → nếu đúng trả UserPrincipal → tạo JWT → trả `AuthResponse`.

### 5.3 Request cần đăng nhập (Cart, Orders, Comments)

1. Client gửi kèm header: `Authorization: Bearer <token>`.
2. `JwtAuthenticationFilter` parse token, set `Authentication` (UserPrincipal + roles) vào SecurityContext.
3. Controller dùng `AuthUtil.getCurrentUserId()` để lấy userId từ SecurityContext, gọi service với userId (ví dụ: cart/order theo user hiện tại).

### 5.4 Tạo đơn hàng (Create Order)

1. Client: `POST /api/orders` với body (items[], shippingInfo, note).
2. `OrderController` lấy userId từ `AuthUtil.getCurrentUserId()`, gọi `OrderService.createOrder(userId, request)`.
3. Service: load user, tạo `Order` (status PENDING), với từng item tạo `OrderItem` (product, quantity, price, size), tính `totalPrice`, lưu order + orderItems. Không tự xóa giỏ hàng (logic có thể mở rộng sau).

### 5.5 Admin (ví dụ: cập nhật trạng thái đơn)

1. Client gửi JWT của user có role ADMIN.
2. Filter set SecurityContext với roles [ADMIN].
3. `PUT /api/admin/orders/{id}/status?status=PROCESSING` → `AdminOrderController` → `OrderService.updateOrderStatus(id, status)` (chỉ khi user đã qua filter và `@PreAuthorize("hasRole('ADMIN')")`).

---

## 6. API tóm tắt theo nhóm

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`.
- **Categories (public):** `GET /api/categories`.
- **Products (public):** `GET /api/products` (page, size, categoryId, keyword), `GET /api/products/{id}`.
- **Cart:** `GET /api/cart`, `POST /api/cart/add`, `PUT /api/cart/{itemId}?quantity=`, `DELETE /api/cart/{itemId}`, `DELETE /api/cart`.
- **Orders:** `POST /api/orders`, `GET /api/orders/my`, `GET /api/orders/my/{id}`.
- **Comments:** `GET /api/products/{productId}/comments`, `POST /api/products/{productId}/comments`, `DELETE /api/products/{productId}/comments/{commentId}`.
- **Admin – Categories:** GET/POST/PUT/DELETE `/api/admin/categories` (có phân trang).
- **Admin – Products:** GET/POST/PUT/DELETE `/api/admin/products`.
- **Admin – Orders:** GET `/api/admin/orders`, PUT `/api/admin/orders/{id}/status?status=`.
- **Admin – Users:** GET `/api/admin/users`, GET `/api/admin/users/{id}`.
- **Admin – Comments:** DELETE `/api/admin/comments/{id}`.
- **Admin – Stats:** GET `/api/admin/stats/revenue`.

Response chuẩn: `ApiResponse<T>` với `success`, `message`, `data`. Danh sách có phân trang dùng `PageResponse<T>` (content, page, size, totalElements, totalPages, first, last).

---

## 7. Database và cấu hình

**Hướng dẫn chi tiết kết nối database:** xem [DATABASE_CONNECTION.md](DATABASE_CONNECTION.md) (cấu hình H2/MySQL, luồng kết nối, H2 Console, profile MySQL, lỗi thường gặp).

### 7.1 Profile mặc định (H2)

- File: `application.yml`.
- Datasource: `jdbc:h2:mem:ecomdb`, driver H2, user `sa`, không mật khẩu.
- JPA: `ddl-auto: update`, dialect H2.
- H2 console bật (dev): http://localhost:8081/h2-console.
- **DataSeeder** (profile `!test`): tạo roles USER/ADMIN, user admin (`admin@novawear.com` / `Admin@123`), user test, categories, products mẫu.

### 7.2 Profile MySQL

- File: `application-mysql.yml`.
- Datasource: `jdbc:mysql://localhost:3306/ecommerce?...`, driver MySQL, username/password cấu hình trong file.
- JPA dialect: MySQL.
- Chạy với: `-Dspring-boot.run.profiles=mysql` hoặc `SPRING_PROFILES_ACTIVE=mysql`.
- Schema/seed SQL: xem `src/main/resources/sql/` (schema-mysql.sql, data-mysql.sql, init-mysql-full.sql).

### 7.3 Cấu hình chung (application.yml)

- `server.port`: 8081.
- `jwt.secret`, `jwt.expiration-ms`: dùng cho JWT.
- `app.cors.allowed-origins`: danh sách origin frontend, cách nhau bằng dấu phẩy.
- SpringDoc: `/v3/api-docs`, `/swagger-ui.html`.

---

## 8. Xử lý lỗi

`GlobalExceptionHandler` (@RestControllerAdvice):

| Exception | HTTP | Nội dung |
|-----------|------|----------|
| MethodArgumentNotValidException (validation body) | 400 | Gộp message từ @Valid (field errors) vào body ApiResponse.error(message). |
| BadCredentialsException (login sai) | 401 | ApiResponse.error("Invalid email or password"). |
| ResourceNotFoundException | 404 | ApiResponse.error(message). |
| RuntimeException khác | 400 | ApiResponse.error(ex.getMessage()). |

Client luôn nhận body dạng `{ "success": false, "message": "..." }` (hoặc kèm `data` khi thành công).

---

## 9. Chạy server và kiểm tra

### 9.1 Chạy (Maven Wrapper)

```bash
cd server
.\mvnw.cmd spring-boot:run
```

Dùng MySQL:

```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

### 9.2 Kiểm tra

- **Swagger UI:** http://localhost:8081/swagger-ui.html  
- **API docs JSON:** http://localhost:8081/v3/api-docs  
- **Health (nếu bật actuator):** http://localhost:8081/actuator  

### 9.3 Tài khoản mặc định (H2 + DataSeeder)

- Admin: `admin@novawear.com` / `Admin@123`
- User: `user@novawear.com` / `User@123`

(Với MySQL dùng script SQL seed: có thể dùng admin/password như trong file seed, tùy script.)

---

## 10. Tóm tắt luồng request

1. Request tới server → CORS áp dụng.
2. `JwtAuthenticationFilter`: nếu có `Authorization: Bearer <token>` và token hợp lệ → set Authentication (UserPrincipal + roles) vào SecurityContext.
3. `SecurityFilterChain`: so khớp URL với quyền (permitAll / hasRole("ADMIN") / authenticated).
4. Nếu không đủ quyền → 403; nếu chưa đăng nhập khi cần → 401.
5. Controller nhận request, lấy userId từ AuthUtil (nếu cần), gọi service.
6. Service gọi repository, xử lý nghiệp vụ, trả DTO.
7. Controller bọc trong ApiResponse/PageResponse, trả JSON.
8. Nếu có exception → GlobalExceptionHandler trả JSON lỗi thống nhất.

Tài liệu này mô tả đầy đủ cách server hoạt động; khi thay đổi endpoint hoặc bảo mật, chỉnh lại SecurityConfig và controller tương ứng.
