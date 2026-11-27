-- =========================================================================
-- POLY COFFEE MANAGEMENT - MYSQL SCHEMA & SEED DATA
-- Database: poly_coffee
-- Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
-- =========================================================================

CREATE TABLE IF NOT EXISTS users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    fullname VARCHAR(150) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone    VARCHAR(20)  NOT NULL,
    role     VARCHAR(30)  NOT NULL DEFAULT 'CUSTOMER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS products (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(150) NOT NULL,
    price    DOUBLE       NOT NULL,
    quantity INT          NOT NULL,
    category VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (fullname, username, password, phone, role)
SELECT 'Quản Trị Viên', 'admin', 'Admin@123', '0901234567', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (fullname, username, password, phone, role)
SELECT 'Trần Quang Bình', 'binhtq7', 'Pass@123', '0909876543', 'CUSTOMER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'binhtq7');

INSERT INTO products (name, price, quantity, category)
SELECT 'Cà phê sữa đá', 29000, 100, 'Cà phê'
WHERE NOT EXISTS (SELECT 1 FROM products);

INSERT INTO products (name, price, quantity, category)
SELECT 'Bạc xỉu Sài Gòn', 32000, 80, 'Cà phê'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Bạc xỉu Sài Gòn');

INSERT INTO products (name, price, quantity, category)
SELECT 'Trà đào cam sả', 35000, 60, 'Trà'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Trà đào cam sả');

INSERT INTO products (name, price, quantity, category)
SELECT 'Cà phê đen đá', 25000, 120, 'Cà phê'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Cà phê đen đá');
