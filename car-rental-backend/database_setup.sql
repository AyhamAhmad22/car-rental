-- ===============================
-- CAR RENTAL DATABASE SETUP
-- ===============================
-- Run this script in MySQL Workbench to create the database and tables

-- ===============================
-- DATABASE
-- ===============================
CREATE DATABASE IF NOT EXISTS car_rental_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE car_rental_db;

-- ===============================
-- USERS
-- ===============================
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  phone VARCHAR(30),
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('customer','employee','manager') NOT NULL DEFAULT 'customer',
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===============================
-- EMPLOYEES (extends users)
-- ===============================
CREATE TABLE IF NOT EXISTS employees (
  user_id BIGINT PRIMARY KEY,
  job_title VARCHAR(60),
  hire_date DATE,
  FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE
);

-- ===============================
-- CARS
-- ===============================
CREATE TABLE IF NOT EXISTS cars (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  brand VARCHAR(60) NOT NULL,
  model VARCHAR(60) NOT NULL,
  year INT NOT NULL,
  type ENUM('SUV','Sedan','Hatchback','Coupe','Van','Pickup') NOT NULL,
  plate_number VARCHAR(30) NOT NULL UNIQUE,
  daily_price DECIMAL(12,2) NOT NULL,
  status ENUM('available','unavailable','maintenance') NOT NULL DEFAULT 'available',
  seats INT DEFAULT 5,
  transmission ENUM('automatic','manual') DEFAULT 'automatic',
  fuel_type ENUM('gasoline','diesel','hybrid','electric') DEFAULT 'gasoline',
  image_url TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cars_status ON cars(status);
CREATE INDEX idx_cars_type ON cars(type);

-- ===============================
-- LOCATIONS
-- ===============================
CREATE TABLE IF NOT EXISTS locations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  city VARCHAR(60) DEFAULT 'Ramallah',
  address TEXT,
  lat DECIMAL(10,7),
  lng DECIMAL(10,7),
  is_active TINYINT(1) NOT NULL DEFAULT 1
);

-- ===============================
-- BOOKINGS
-- ===============================
CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  car_id BIGINT NOT NULL,

  pickup_location_id BIGINT NULL,
  dropoff_location_id BIGINT NULL,

  pickup_location_text TEXT,
  dropoff_location_text TEXT,

  pickup_datetime DATETIME NOT NULL,
  return_datetime DATETIME NOT NULL,

  total_days INT NOT NULL,
  total_price DECIMAL(12,2) NOT NULL,

  status ENUM('pending','confirmed','active','completed','cancelled')
    NOT NULL DEFAULT 'pending',

  assigned_employee_id BIGINT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (customer_id) REFERENCES users(id),
  FOREIGN KEY (car_id) REFERENCES cars(id),
  FOREIGN KEY (pickup_location_id) REFERENCES locations(id),
  FOREIGN KEY (dropoff_location_id) REFERENCES locations(id),
  FOREIGN KEY (assigned_employee_id) REFERENCES employees(user_id)
);

CREATE INDEX idx_bookings_customer ON bookings(customer_id);
CREATE INDEX idx_bookings_car ON bookings(car_id);
CREATE INDEX idx_bookings_status ON bookings(status);

-- ===============================
-- WALLETS
-- ===============================
CREATE TABLE IF NOT EXISTS wallets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  balance DECIMAL(12,2) NOT NULL DEFAULT 0,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ===============================
-- WALLET TRANSACTIONS
-- ===============================
CREATE TABLE IF NOT EXISTS wallet_transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  wallet_id BIGINT NOT NULL,
  booking_id BIGINT NULL,
  amount DECIMAL(12,2) NOT NULL,
  type ENUM('topup','debit','refund') NOT NULL,
  note VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (wallet_id) REFERENCES wallets(id),
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

CREATE INDEX idx_wallet_tx_wallet ON wallet_transactions(wallet_id);

-- ===============================
-- PAYMENTS
-- ===============================
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL UNIQUE,
  method ENUM('wallet','card','cash') NOT NULL DEFAULT 'wallet',
  amount DECIMAL(12,2) NOT NULL,
  status ENUM('pending','paid','failed','refunded') NOT NULL DEFAULT 'pending',
  transaction_ref VARCHAR(100),
  paid_at DATETIME NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- ===============================
-- NOTIFICATIONS
-- ===============================
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  booking_id BIGINT NULL,
  title VARCHAR(120) NOT NULL,
  body TEXT NOT NULL,
  scheduled_at DATETIME NOT NULL,
  sent_at DATETIME NULL,
  status ENUM('scheduled','sent','cancelled') NOT NULL DEFAULT 'scheduled',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- ===============================
-- SAMPLE DATA (Optional - for testing)
-- ===============================

-- Insert sample locations
INSERT INTO locations (name, city, address, is_active) VALUES
('Main Branch', 'Ramallah', 'City Center, Main Street', 1),
('Airport Branch', 'Ramallah', 'Near Airport', 1),
('Downtown Branch', 'Ramallah', 'Downtown Area', 1)
ON DUPLICATE KEY UPDATE name=name;

-- Insert sample cars
INSERT INTO cars (brand, model, year, type, plate_number, daily_price, status, seats, transmission, fuel_type) VALUES
('Toyota', 'Camry', 2023, 'Sedan', 'ABC-1234', 50.00, 'available', 5, 'automatic', 'gasoline'),
('Honda', 'CR-V', 2023, 'SUV', 'XYZ-5678', 70.00, 'available', 5, 'automatic', 'gasoline'),
('BMW', 'X5', 2022, 'SUV', 'BMW-9999', 120.00, 'available', 7, 'automatic', 'gasoline'),
('Kia', 'Picanto', 2023, 'Hatchback', 'KIA-1111', 35.00, 'available', 5, 'manual', 'gasoline')
ON DUPLICATE KEY UPDATE brand=brand;
