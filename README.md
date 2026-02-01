# Novawear E-commerce Admin API

Backend REST API cho đồ án J2EE - Hệ thống bán hàng trực tuyến Novawear.

## Tech Stack

- **Spring Boot 3.3.5** - Web, Data JPA, Security, Validation
- **H2 / MySQL** - Database (H2 cho dev, MySQL cho production)
- **JWT** - Authentication
- **Springdoc OpenAPI** - Swagger UI tại `/swagger-ui.html`

## Chạy ứng dụng

```bash
./mvnw spring-boot:run
```

Server chạy tại: **http://localhost:8081** (port 8081 nếu 8080 bận)

## API Endpoints

### Public (không cần auth)
- `POST /api/auth/register` - Đăng ký
- `POST /api/auth/login` - Đăng nhập
- `GET /api/categories` - Danh mục
- `GET /api/products` - Sản phẩm (search, filter, pagination)
- `GET /api/products/{id}` - Chi tiết sản phẩm
- `GET /api/products/{id}/comments` - Bình luận sản phẩm

### User (cần JWT, role USER)
- `GET /api/cart` - Xem giỏ hàng
- `POST /api/cart/add` - Thêm vào giỏ
- `PUT /api/cart/{itemId}` - Cập nhật số lượng
- `DELETE /api/cart/{itemId}` - Xóa khỏi giỏ
- `POST /api/orders` - Tạo đơn hàng
- `GET /api/orders/my` - Đơn hàng của tôi
- `POST /api/products/{id}/comments` - Thêm bình luận

### Admin (cần JWT, role ADMIN)
- `GET/POST/PUT/DELETE /api/admin/categories` - CRUD danh mục
- `GET/POST/PUT/DELETE /api/admin/products` - CRUD sản phẩm
- `GET /api/admin/orders` - Danh sách đơn
- `PUT /api/admin/orders/{id}/status` - Cập nhật trạng thái
- `GET /api/admin/users` - Danh sách user
- `GET /api/admin/stats/revenue?from=...&to=...` - Thống kê doanh thu
- `DELETE /api/admin/comments/{id}` - Xóa bình luận

## Tài khoản mặc định (sau khi seed)

| Email | Password | Role |
|-------|----------|------|
| admin@novawear.com | Admin@123 | ADMIN |
| user@novawear.com | User@123 | USER |

## Cấu hình MySQL (production)

Trong `application.yml`, bỏ comment phần MySQL và cập nhật URL, username, password.

## Swagger

Truy cập **http://localhost:8081/swagger-ui.html** để xem và test API.
