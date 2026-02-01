# Hướng dẫn setup MySQL cho dự án E-commerce Admin API

Dự án hiện dùng H2 in-memory. Để chạy với MySQL (phù hợp cho production hoặc dev thật), làm theo các bước dưới.

---

## 1. Cài đặt MySQL trên Windows

### Cách 1: MySQL Installer (khuyến nghị)

1. **Tải MySQL Installer**
   - Vào: https://dev.mysql.com/downloads/installer/
   - Chọn **Windows (x86, 64-bit), MSI Installer** (hoặc phiên bản mới nhất tương thích).

2. **Chạy installer**
   - Chọn **Custom** để chọn đúng thành phần.
   - Thêm:
     - **MySQL Server** (ví dụ 8.0.x)
     - **MySQL Workbench** (optional, dùng để quản lý DB)
   - Next → Execute → Next. Cấu hình:
     - **Config Type**: Development Computer (hoặc Server Computer nếu cần).
     - **Port**: `3306` (mặc định).
     - **Root password**: đặt mật khẩu và **ghi nhớ** (dùng cho `spring.datasource.password`).
   - Hoàn tất cài đặt.

3. **Kiểm tra MySQL chạy**
   - Mở **Services** (Win + R → `services.msc`).
   - Tìm **MySQL80** (hoặc tên tương tự) → Status = Running.
   - Hoặc mở CMD/PowerShell:
   ```powershell
   mysql --version
   ```

### Cách 2: Chocolatey

```powershell
# Cài Chocolatey nếu chưa có: https://chocolatey.org/install
choco install mysql
# Sau khi cài, set password cho root (xem tài liệu MySQL).
```

---

## 2. Tạo database và user (nếu cần)

### Dùng MySQL Command Line

1. **Đăng nhập MySQL**
   ```powershell
   mysql -u root -p
   ```
   Nhập mật khẩu root đã đặt khi cài.

2. **Tạo database và user**
   ```sql
   -- Tạo database
   CREATE DATABASE ecommerce
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;

   -- Tạo user (thay YOUR_PASSWORD bằng mật khẩu bạn chọn)
   CREATE USER 'ecom_user'@'localhost' IDENTIFIED BY 'YOUR_PASSWORD';

   -- Cấp quyền
   GRANT ALL PRIVILEGES ON ecommerce.* TO 'ecom_user'@'localhost';
   FLUSH PRIVILEGES;

   -- Thoát
   EXIT;
   ```

3. **Nếu chỉ dùng user `root`**
   - Chỉ cần tạo database:
   ```sql
   CREATE DATABASE ecommerce
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   EXIT;
   ```
   - Trong `application.yml` dùng `username: root` và `password: <mật khẩu root>`.

---

## 3. Cấu hình Spring Boot để dùng MySQL

### Bước 1: Chỉnh `application.yml`

Mở file: `server/src/main/resources/application.yml`.

**Cách A – Chuyển hẳn sang MySQL (ghi đè H2):**

Thay phần `spring.datasource` và `spring.jpa` hiện tại bằng:

```yaml
spring:
  application:
    name: ecommerce-admin-api
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root              # hoặc ecom_user
    password: YOUR_PASSWORD     # mật khẩu MySQL của bạn
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect
    defer-datasource-initialization: true
  sql:
    init:
      mode: always
```

- `YOUR_PASSWORD`: mật khẩu user MySQL (`root` hoặc `ecom_user`).
- `username`: `root` hoặc `ecom_user` tùy bạn tạo ở bước 2.
- `serverTimezone=Asia/Ho_Chi_Minh`: tránh lệch giờ; có thể đổi múi giờ khác nếu cần.

**Cách B – Giữ H2 cho dev, MySQL cho profile `mysql`:**

1. Giữ nguyên cấu hình mặc định (H2) khi không chỉ định profile.
2. Tạo file `application-mysql.yml` trong `server/src/main/resources/` với nội dung:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: YOUR_PASSWORD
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

3. Chạy ứng dụng với MySQL:
   ```powershell
   cd server
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
   Hoặc trong IDE: thêm VM option / Active profile: `mysql`.

### Bước 2: Kiểm tra dependency MySQL

Trong `server/pom.xml` đã có:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

Không cần thêm gì. Chạy `mvn clean install` nếu chưa build.

---

## 4. Chạy ứng dụng và kiểm tra

1. **Đảm bảo MySQL đang chạy** (service MySQL80 hoặc `mysql --version`).

2. **Chạy server**
   ```powershell
   cd "C:\CODE PROJECT 3\DO AN J2EE\server"
   mvn spring-boot:run
   ```
   (Nếu dùng profile `mysql`: thêm `-Dspring-boot.run.profiles=mysql`.)

3. **Kiểm tra**
   - Ứng dụng chạy không lỗi, log không có exception kết nối DB.
   - Hibernate sẽ tự tạo/cập nhật bảng khi `ddl-auto: update`.
   - Gọi API (ví dụ Swagger: http://localhost:8081/swagger-ui.html) và thao tác dữ liệu, sau đó kiểm tra trong MySQL (Workbench hoặc `mysql -u root -p ecommerce`) xem có bảng và dữ liệu.

---

## 5. Lỗi thường gặp

| Lỗi | Cách xử lý |
|-----|------------|
| `Access denied for user 'root'@'localhost'` | Sai mật khẩu hoặc user. Kiểm tra lại `username`/`password` trong `application.yml` và quyền user trong MySQL. |
| `Unknown database 'ecommerce'` | Chưa tạo DB. Chạy `CREATE DATABASE ecommerce;` trong MySQL. |
| `Communications link failure` / `Connection refused` | MySQL chưa chạy hoặc sai port. Kiểm tra service MySQL, port 3306, firewall. |
| `Public Key Retrieval is not allowed` | Thêm vào URL: `allowPublicKeyRetrieval=true` (đã có trong mẫu trên). |
| Charset / tiếng Việt bị lỗi | Đảm bảo DB tạo với `utf8mb4` và `utf8mb4_unicode_ci` như bước 2. |

---

## 6. Tóm tắt nhanh

1. Cài MySQL (Installer hoặc Chocolatey), nhớ mật khẩu root.
2. Tạo database: `CREATE DATABASE ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
3. Sửa `server/src/main/resources/application.yml`: url MySQL, username, password, dialect MySQL; hoặc dùng `application-mysql.yml` + profile `mysql`.
4. Chạy `mvn spring-boot:run` (hoặc với profile `mysql`).

Sau khi làm đúng các bước trên, ứng dụng sẽ kết nối MySQL và dùng MySQL làm database thay cho H2.
