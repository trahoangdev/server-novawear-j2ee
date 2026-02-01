# Hướng dẫn chi tiết kết nối Database – E-commerce Admin API

Tài liệu mô tả cách server kết nối tới database (H2 và MySQL): cấu hình, luồng khởi tạo, kiểm tra và xử lý lỗi.

---

## 1. Tổng quan

Server dùng **Spring Data JPA** + **HikariCP** (connection pool mặc định của Spring Boot) để kết nối database.

| Mục | H2 (mặc định) | MySQL |
|-----|----------------|-------|
| **Khi nào dùng** | Dev/test nhanh, không cài DB | Dev thật, production |
| **Cấu hình** | `application.yml` | `application-mysql.yml` + profile `mysql` |
| **Driver** | `org.h2.Driver` | `com.mysql.cj.jdbc.Driver` |
| **Schema** | Tự tạo (ddl-auto: update) + DataSeeder | Chạy SQL init hoặc ddl-auto: update |

- **H2:** In-memory, không cần cài gì, mất dữ liệu khi tắt server.
- **MySQL:** Cần cài MySQL, tạo database `ecommerce`, cấu hình username/password trong file profile.

---

## 2. Kết nối H2 (mặc định)

### 2.1 Cấu hình trong `application.yml`

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:ecomdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
```

| Thuộc tính | Ý nghĩa |
|------------|--------|
| `url` | `jdbc:h2:mem:ecomdb` – database in-memory tên `ecomdb` |
| `username` | `sa` (super admin, mặc định H2) |
| `password` | Để trống |
| `h2.console.enabled` | Bật H2 Console để xem DB qua browser |
| `ddl-auto: update` | Hibernate tự tạo/cập nhật bảng theo entity |
| `dialect` | Dùng H2Dialect cho H2 |

### 2.2 Luồng kết nối khi khởi động

1. Spring Boot đọc `spring.datasource.*` → tạo bean `DataSource` (HikariCP).
2. JPA/Hibernate khởi tạo với dialect H2 → kết nối tới `jdbc:h2:mem:ecomdb`.
3. Với `ddl-auto: update`, Hibernate tạo/cập nhật bảng (roles, users, categories, products, …).
4. `DataSeeder` (CommandLineRunner, profile `!test`) chạy sau khi context sẵn sàng → seed roles, admin/user, categories, products.

### 2.3 H2 Console (xem dữ liệu)

- **URL:** http://localhost:8081/h2-console (khi server đang chạy).
- **JDBC URL:** `jdbc:h2:mem:ecomdb`
- **User:** `sa`
- **Password:** (để trống)

Sau khi đăng nhập có thể chạy SQL (ví dụ `SELECT * FROM users;`) để kiểm tra dữ liệu.

### 2.4 Chạy server với H2

```bash
cd server
.\mvnw.cmd spring-boot:run
```

Không cần chỉ định profile → dùng `application.yml` → kết nối H2.

---

## 3. Kết nối MySQL

### 3.1 Chuẩn bị MySQL

1. **Cài MySQL** (MySQL Server 8.x) trên máy, nhớ mật khẩu user `root`.
2. **Tạo database:**

   ```sql
   CREATE DATABASE ecommerce
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```

   (Có thể chạy trong MySQL Workbench hoặc `mysql -u root -p`.)

3. **(Tùy chọn)** Chạy script khởi tạo bảng + dữ liệu mẫu:
   - Một file: `src/main/resources/sql/init-mysql-full.sql`
   - Hoặc riêng: `schema-mysql.sql` rồi `data-mysql.sql`

   Xem thêm: [SETUP_MYSQL.md](../../SETUP_MYSQL.md) (ở thư mục gốc project).

### 3.2 Cấu hình trong `application-mysql.yml`

File: `server/src/main/resources/application-mysql.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: '190704'
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
  h2:
    console:
      enabled: false
```

| Thuộc tính | Ý nghĩa |
|------------|--------|
| `url` | `localhost:3306`, database `ecommerce`. Tham số: `useSSL=false`, `serverTimezone=...`, `allowPublicKeyRetrieval=true` (tránh lỗi public key khi auth). |
| `driver-class-name` | Driver JDBC MySQL (mysql-connector-j). |
| `username` | User MySQL (ví dụ `root` hoặc user riêng). |
| `password` | Mật khẩu user (đặt đúng với MySQL của bạn). |
| `dialect` | Hibernate dùng MySQLDialect. |
| `h2.console.enabled` | Tắt H2 console khi dùng MySQL. |

**Đổi host/port/database:** Sửa trong `url`, ví dụ:

- Host khác: `jdbc:mysql://192.168.1.10:3306/ecommerce?...`
- Port khác: `...://localhost:3307/ecommerce?...`

### 3.3 Kích hoạt profile MySQL

Profile `mysql` khiến Spring Boot load thêm `application-mysql.yml` và **ghi đè** các thuộc tính datasource/JPA trong file đó lên `application.yml`.

**Cách 1 – Command line (Maven Wrapper):**

```bash
cd server
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

**Cách 2 – Biến môi trường:**

```bash
set SPRING_PROFILES_ACTIVE=mysql
.\mvnw.cmd spring-boot:run
```

**Cách 3 – IDE (IntelliJ / VS Code):**

- Run Configuration → Active profiles: `mysql`.
- Hoặc VM options: `-Dspring.profiles.active=mysql`.

### 3.4 Luồng kết nối khi dùng MySQL

1. Ứng dụng khởi động với profile `mysql` → load `application-mysql.yml`.
2. `DataSource` dùng URL/user/password MySQL → HikariCP tạo pool kết nối tới `localhost:3306/ecommerce`.
3. Hibernate dùng MySQLDialect, `ddl-auto: update` → tạo/cập nhật bảng phù hợp MySQL.
4. DataSeeder (nếu chạy, profile `!test`) seed dữ liệu vào MySQL (nếu bảng trống).

### 3.5 Kiểm tra kết nối MySQL thành công

- Log có dòng kiểu: `HikariPool-1 - Start completed` hoặc `Added connection com.mysql.cj.jdbc.ConnectionImpl@...`.
- Không có exception: `Communications link failure`, `Access denied`, `Unknown database 'ecommerce'`.

Có thể gọi API (Swagger hoặc Postman) rồi kiểm tra dữ liệu trong MySQL (Workbench hoặc `mysql` CLI).

---

## 4. Chuyển đổi giữa H2 và MySQL

| Muốn dùng | Hành động |
|-----------|------------|
| **H2** | Chạy không profile: `.\mvnw.cmd spring-boot:run` |
| **MySQL** | Chạy với profile `mysql`: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"` |

Không cần sửa code; chỉ cần đúng cấu hình trong `application.yml` (H2) và `application-mysql.yml` (MySQL) + bật profile khi cần MySQL.

---

## 5. Cấu hình nâng cao (HikariCP)

Spring Boot mặc định dùng HikariCP. Có thể tùy chỉnh trong `application.yml` hoặc `application-mysql.yml`:

```yaml
spring:
  datasource:
    url: ...
    username: ...
    password: ...
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
```

| Thuộc tính | Ý nghĩa (gợi ý) |
|------------|-------------------|
| `maximum-pool-size` | Số kết nối tối đa trong pool (mặc định thường 10). |
| `minimum-idle` | Số kết nối tối thiểu giữ idle. |
| `connection-timeout` | Timeout chờ kết nối (ms). |
| `idle-timeout` | Thời gian kết nối idle trước khi bị thu hồi (ms). |

---

## 6. Lỗi thường gặp và cách xử lý

| Lỗi / Triệu chứng | Nguyên nhân thường gặp | Cách xử lý |
|-------------------|------------------------|------------|
| `Access denied for user 'root'@'localhost'` | Sai mật khẩu hoặc user MySQL. | Kiểm tra `username`/`password` trong `application-mysql.yml`; đảm bảo user có quyền trên DB `ecommerce`. |
| `Unknown database 'ecommerce'` | Chưa tạo database. | Chạy `CREATE DATABASE ecommerce ...` trong MySQL. |
| `Communications link failure` / `Connection refused` | MySQL chưa chạy hoặc sai host/port. | Khởi động MySQL (service/cửa sổ dịch vụ); kiểm tra `url` (host, port 3306); firewall. |
| `Public Key Retrieval is not allowed` | MySQL driver từ chối lấy public key. | Thêm vào URL: `allowPublicKeyRetrieval=true` (đã có trong mẫu `application-mysql.yml`). |
| `The server time zone value '...' is unrecognized` | Múi giờ không tương thích. | Thêm vào URL: `serverTimezone=Asia/Ho_Chi_Minh` (hoặc múi giờ phù hợp). |
| Charset / tiếng Việt lỗi | Database hoặc bảng không dùng utf8mb4. | Tạo DB với `CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`; kiểm tra collation bảng. |
| H2: không thấy bảng / dữ liệu | H2 in-memory: mỗi lần restart = DB mới. | Bình thường với H2; dùng DataSeeder hoặc chuyển MySQL nếu cần giữ dữ liệu. |

---

## 7. Tóm tắt nhanh

- **H2:** Cấu hình trong `application.yml` → chạy `.\mvnw.cmd spring-boot:run` → dùng H2 Console nếu cần xem dữ liệu.
- **MySQL:** Tạo database `ecommerce`, cấu hình `application-mysql.yml` (url, username, password) → chạy với profile `mysql` → kiểm tra log và API.

Chi tiết cài đặt MySQL và tạo DB/user: xem [SETUP_MYSQL.md](../../SETUP_MYSQL.md).  
Tổng quan server và cấu hình chung: xem [SERVER_DOCS.md](SERVER_DOCS.md).
