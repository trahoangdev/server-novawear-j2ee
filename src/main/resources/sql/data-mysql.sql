-- ============================================================
-- Seed data - E-commerce Admin API
-- Chạy SAU schema-mysql.sql (khi dùng init thủ công)
-- ============================================================

USE ecommerce;

-- ------------------------------------------------------------
-- Roles
-- ------------------------------------------------------------
INSERT INTO `roles` (`id`, `name`) VALUES
(1, 'USER'),
(2, 'ADMIN');

-- ------------------------------------------------------------
-- Admin mẫu (email: admin@novawear.com, password: password)
-- Hash BCrypt chuẩn cho "password" - đổi sau khi đăng nhập lần đầu
-- ------------------------------------------------------------
INSERT INTO `users` (`id`, `email`, `password`, `full_name`, `phone`, `created_at`) VALUES
(1, 'admin@novawear.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Admin NovaWear', NULL, NOW());

INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES
(1, 2);

-- ------------------------------------------------------------
-- Categories mẫu
-- ------------------------------------------------------------
INSERT INTO `categories` (`id`, `name`, `slug`, `description`) VALUES
(1, 'Áo thun', 'ao-thun', 'Áo thun nam, nữ chất liệu cao cấp'),
(2, 'Áo khoác', 'ao-khoac', 'Áo khoác gió, hoodie, jacket'),
(3, 'Quần', 'quan', 'Quần jean, quần short'),
(4, 'Phụ kiện', 'phu-kien', 'Mũ, túi, ví');

-- ------------------------------------------------------------
-- Products mẫu
-- ------------------------------------------------------------
INSERT INTO `products` (`id`, `name`, `price`, `original_price`, `stock`, `description`, `image_urls`, `sizes`, `discount_percent`, `category_id`) VALUES
(1, 'Áo thun basic trắng', 199000, 249000, 100, 'Áo thun cotton 100%, form regular.', '["/images/tshirt-1.jpg"]', '["S", "M", "L", "XL"]', 20, 1),
(2, 'Hoodie trùm đầu đen', 449000, NULL, 50, 'Hoodie nỉ dày, có túi kangaroo.', '["/images/hoodie-1.jpg"]', '["S", "M", "L", "XL"]', NULL, 2),
(3, 'Áo khoác gió nhẹ', 399000, 499000, 30, 'Áo khoác chống nước nhẹ.', '["/images/jacket-1.jpg"]', '["M", "L", "XL"]', 20, 2);
