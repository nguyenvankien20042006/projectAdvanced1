CREATE DATABASE IF NOT EXISTS cyber_center_db;
USE cyber_center_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS pc_stations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    station_code VARCHAR(30) NOT NULL UNIQUE,
    area_type VARCHAR(30) NOT NULL,
    configuration VARCHAR(255) NOT NULL,
    hourly_rate DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS menu_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price DECIMAL(12,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1
);

SET @has_is_active := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'menu_items'
      AND COLUMN_NAME = 'is_active'
);
SET @alter_menu_items := IF(
    @has_is_active = 0,
    'ALTER TABLE menu_items ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1',
    'SELECT 1'
);
PREPARE stmt FROM @alter_menu_items;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    pc_station_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    estimated_amount DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES users(id),
    CONSTRAINT fk_booking_pc FOREIGN KEY (pc_station_id) REFERENCES pc_stations(id)
);

CREATE TABLE IF NOT EXISTS food_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_order_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES food_orders(id),
    CONSTRAINT fk_order_item_menu FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_before DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_transaction_user FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO users(full_name, phone, username, password_hash, balance, role)
SELECT 'System Admin', '0900000000', 'admin', SHA2('admin123', 256), 0, 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users(full_name, phone, username, password_hash, balance, role)
SELECT 'Staff One', '0911111111', 'staff', SHA2('staff123', 256), 0, 'STAFF'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'staff');

INSERT INTO users(full_name, phone, username, password_hash, balance, role)
SELECT 'Nguyen Van A', '0901234567', 'customer1', SHA2('customer123', 256), 500000, 'CUSTOMER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer1');

INSERT INTO users(full_name, phone, username, password_hash, balance, role)
SELECT 'Tran Thi B', '0912345678', 'customer2', SHA2('customer123', 256), 350000, 'CUSTOMER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer2');

INSERT INTO pc_stations(station_code, area_type, configuration, hourly_rate, status)
SELECT 'PC-01', 'STANDARD', 'CPU i5 | RAM 16GB | RTX 3060', 12000, 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM pc_stations WHERE station_code = 'PC-01');

INSERT INTO pc_stations(station_code, area_type, configuration, hourly_rate, status)
SELECT 'PC-02', 'STANDARD', 'CPU i5 | RAM 16GB | RTX 3060', 12000, 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM pc_stations WHERE station_code = 'PC-02');

INSERT INTO pc_stations(station_code, area_type, configuration, hourly_rate, status)
SELECT 'PC-VIP-01', 'VIP', 'CPU i7 | RAM 32GB | RTX 4070', 20000, 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM pc_stations WHERE station_code = 'PC-VIP-01');

INSERT INTO pc_stations(station_code, area_type, configuration, hourly_rate, status)
SELECT 'STREAM-01', 'STREAM_ROOM', 'CPU i7 | RAM 32GB | RTX 4070 | Mic | Webcam', 25000, 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM pc_stations WHERE station_code = 'STREAM-01');

INSERT INTO menu_items(item_name, description, price, stock_quantity)
SELECT 'Mi tom trung', 'Mi tom kem 1 qua trung', 18000, 30
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE item_name = 'Mi tom trung');

INSERT INTO menu_items(item_name, description, price, stock_quantity)
SELECT 'Com chien xuc xich', 'Com chien trung va xuc xich', 35000, 20
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE item_name = 'Com chien xuc xich');

INSERT INTO menu_items(item_name, description, price, stock_quantity)
SELECT 'Sting dau', 'Nuoc ngot Sting vi dau chai 330ml', 15000, 50
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE item_name = 'Sting dau');

INSERT INTO menu_items(item_name, description, price, stock_quantity)
SELECT 'Pepsi lon', 'Pepsi lon 330ml', 12000, 40
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE item_name = 'Pepsi lon');

INSERT INTO menu_items(item_name, description, price, stock_quantity)
SELECT 'Tra dao', 'Tra dao mat lanh', 22000, 25
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE item_name = 'Tra dao');

INSERT INTO bookings(customer_id, pc_station_id, start_time, end_time, status, estimated_amount)
SELECT u.id, p.id, '2026-04-01 08:00:00', '2026-04-01 10:00:00', 'CONFIRMED', 24000
FROM users u
JOIN pc_stations p ON p.station_code = 'PC-01'
WHERE u.username = 'customer1'
AND NOT EXISTS (
    SELECT 1 FROM bookings b
    WHERE b.customer_id = u.id
      AND b.pc_station_id = p.id
      AND b.start_time = '2026-04-01 08:00:00'
);

INSERT INTO bookings(customer_id, pc_station_id, start_time, end_time, status, estimated_amount)
SELECT u.id, p.id, '2026-04-01 13:00:00', '2026-04-01 16:00:00', 'PENDING', 60000
FROM users u
JOIN pc_stations p ON p.station_code = 'PC-VIP-01'
WHERE u.username = 'customer2'
AND NOT EXISTS (
    SELECT 1 FROM bookings b
    WHERE b.customer_id = u.id
      AND b.pc_station_id = p.id
      AND b.start_time = '2026-04-01 13:00:00'
);

INSERT INTO bookings(customer_id, pc_station_id, start_time, end_time, status, estimated_amount)
SELECT u.id, p.id, '2026-04-01 19:00:00', '2026-04-01 21:00:00', 'COMPLETED', 50000
FROM users u
JOIN pc_stations p ON p.station_code = 'STREAM-01'
WHERE u.username = 'customer1'
AND NOT EXISTS (
    SELECT 1 FROM bookings b
    WHERE b.customer_id = u.id
      AND b.pc_station_id = p.id
      AND b.start_time = '2026-04-01 19:00:00'
);
