CREATE DATABASE IF NOT EXISTS restaurant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurant_db;

CREATE TABLE IF NOT EXISTS menu_category (
  category_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS menu_item (
  item_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  item_code VARCHAR(255) NOT NULL UNIQUE,
  item_name VARCHAR(255) NOT NULL,
  category_id BIGINT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  dietary_label VARCHAR(255),
  availability_status BOOLEAN DEFAULT TRUE,
  CONSTRAINT fk_menu_item_category FOREIGN KEY (category_id) REFERENCES menu_category(category_id)
);

CREATE TABLE IF NOT EXISTS dining_table (
  table_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  table_number VARCHAR(255) NOT NULL UNIQUE,
  seating_capacity INT NOT NULL,
  section_name VARCHAR(255),
  table_status VARCHAR(255) DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS customer (
  customer_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(255) NOT NULL,
  phone VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  notes VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS reservation (
  reservation_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  reservation_code VARCHAR(255) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL,
  table_id BIGINT NOT NULL,
  reservation_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  guest_count INT NOT NULL,
  status VARCHAR(255) DEFAULT 'CONFIRMED',
  special_request VARCHAR(500),
  CONSTRAINT fk_reservation_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
  CONSTRAINT fk_reservation_table FOREIGN KEY (table_id) REFERENCES dining_table(table_id),
  INDEX idx_reservation_table_date (table_id, reservation_date)
);
