-- ===============================
-- SAMPLE DATA FOR CAR RENTAL APP
-- ===============================
-- Run this AFTER creating users via Postman (see POSTMAN_SETUP.md)
-- This script adds locations, cars, and links employees

USE car_rental_db;

-- ===============================
-- LOCATIONS
-- ===============================
INSERT INTO locations (name, city, address, lat, lng, is_active) VALUES
('Main Branch', 'Ramallah', 'City Center, Main Street', 31.9073, 35.2062, 1),
('Airport Branch', 'Ramallah', 'Near Airport', 31.9200, 35.2200, 1),
('Downtown Branch', 'Ramallah', 'Downtown Area', 31.9000, 35.2000, 1),
('North Branch', 'Nablus', 'City Center', 32.2211, 35.2544, 1),
('South Branch', 'Hebron', 'Main Square', 31.5326, 35.0998, 1)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- ===============================
-- EMPLOYEES (Link to users created via Postman)
-- ===============================
-- Note: Run this AFTER creating employees via Postman
-- Replace user_id with actual IDs from your users table

INSERT INTO employees (user_id, job_title, hire_date) 
SELECT id, 'Rental Agent', '2023-12-01' 
FROM users 
WHERE email = 'mohammed@employee.com' 
AND NOT EXISTS (SELECT 1 FROM employees WHERE user_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com'));

INSERT INTO employees (user_id, job_title, hire_date) 
SELECT id, 'Customer Service', '2023-12-05' 
FROM users 
WHERE email = 'fatima@employee.com' 
AND NOT EXISTS (SELECT 1 FROM employees WHERE user_id = (SELECT id FROM users WHERE email = 'fatima@employee.com'));

INSERT INTO employees (user_id, job_title, hire_date) 
SELECT id, 'Fleet Manager', '2024-01-10' 
FROM users 
WHERE email = 'youssef@employee.com' 
AND NOT EXISTS (SELECT 1 FROM employees WHERE user_id = (SELECT id FROM users WHERE email = 'youssef@employee.com'));

-- ===============================
-- CARS (Manager can add more via Postman/App)
-- ===============================
INSERT INTO cars (brand, model, year, type, plate_number, daily_price, status, seats, transmission, fuel_type, image_url) VALUES
('Toyota', 'Camry', 2023, 'Sedan', 'ABC-1234', 50.00, 'available', 5, 'automatic', 'gasoline', NULL),
('Honda', 'CR-V', 2023, 'SUV', 'XYZ-5678', 70.00, 'available', 5, 'automatic', 'gasoline', NULL),
('BMW', 'X5', 2022, 'SUV', 'BMW-9999', 120.00, 'available', 7, 'automatic', 'gasoline', NULL),
('Kia', 'Picanto', 2023, 'Hatchback', 'KIA-1111', 35.00, 'available', 5, 'manual', 'gasoline', NULL),
('Mercedes', 'C-Class', 2023, 'Sedan', 'MER-2222', 90.00, 'available', 5, 'automatic', 'gasoline', NULL),
('Toyota', 'RAV4', 2023, 'SUV', 'TOY-3333', 65.00, 'available', 5, 'automatic', 'hybrid', NULL),
('Nissan', 'Altima', 2022, 'Sedan', 'NIS-4444', 55.00, 'available', 5, 'automatic', 'gasoline', NULL),
('Hyundai', 'Elantra', 2023, 'Sedan', 'HYU-5555', 45.00, 'available', 5, 'automatic', 'gasoline', NULL),
('Ford', 'Explorer', 2022, 'SUV', 'FOR-6666', 80.00, 'available', 7, 'automatic', 'gasoline', NULL),
('Chevrolet', 'Malibu', 2023, 'Sedan', 'CHE-7777', 50.00, 'available', 5, 'automatic', 'gasoline', NULL),
('Mazda', 'CX-5', 2023, 'SUV', 'MAZ-8888', 60.00, 'maintenance', 5, 'automatic', 'gasoline', NULL),
('Volkswagen', 'Passat', 2022, 'Sedan', 'VW-9999', 55.00, 'unavailable', 5, 'automatic', 'diesel', NULL)
ON DUPLICATE KEY UPDATE brand=VALUES(brand);

-- ===============================
-- WALLETS (For customers - created via Postman)
-- ===============================
-- Note: Run this AFTER creating customers via Postman
INSERT INTO wallets (user_id, balance) 
SELECT id, 500.00 
FROM users 
WHERE email = 'ahmed@customer.com' 
AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = (SELECT id FROM users WHERE email = 'ahmed@customer.com'));

INSERT INTO wallets (user_id, balance) 
SELECT id, 300.00 
FROM users 
WHERE email = 'sara@customer.com' 
AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = (SELECT id FROM users WHERE email = 'sara@customer.com'));

INSERT INTO wallets (user_id, balance) 
SELECT id, 1000.00 
FROM users 
WHERE email = 'omar@customer.com' 
AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = (SELECT id FROM users WHERE email = 'omar@customer.com'));

INSERT INTO wallets (user_id, balance) 
SELECT id, 200.00 
FROM users 
WHERE email = 'layla@customer.com' 
AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = (SELECT id FROM users WHERE email = 'layla@customer.com'));

INSERT INTO wallets (user_id, balance) 
SELECT id, 750.00 
FROM users 
WHERE email = 'khalid@customer.com' 
AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = (SELECT id FROM users WHERE email = 'khalid@customer.com'));

-- ===============================
-- SAMPLE BOOKINGS (with assigned employees)
-- ===============================
-- Note: Run this AFTER creating users and cars
-- This creates bookings and assigns them to employees

INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'ahmed@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'ABC-1234' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  'Main Branch, Ramallah', 'Main Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), 5, 250.00,
  'confirmed', (SELECT user_id FROM employees WHERE job_title = 'Rental Agent' LIMIT 1),
  NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'ahmed@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'ABC-1234')
  AND EXISTS (SELECT 1 FROM employees WHERE job_title = 'Rental Agent')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'ahmed@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'ABC-1234' LIMIT 1)
    AND pickup_datetime = DATE_ADD(NOW(), INTERVAL 5 DAY)
  );

INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'sara@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'XYZ-5678' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Airport Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Airport Branch' LIMIT 1),
  'Airport Branch, Ramallah', 'Airport Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY), 3, 210.00,
  'confirmed', (SELECT user_id FROM employees WHERE job_title = 'Customer Service' LIMIT 1),
  NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'sara@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'XYZ-5678')
  AND EXISTS (SELECT 1 FROM employees WHERE job_title = 'Customer Service')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'sara@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'XYZ-5678' LIMIT 1)
    AND pickup_datetime = DATE_ADD(NOW(), INTERVAL 3 DAY)
  );

INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'omar@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'BMW-9999' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Downtown Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Downtown Branch' LIMIT 1),
  'Downtown Branch, Ramallah', 'Downtown Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY), 5, 600.00,
  'pending', (SELECT user_id FROM employees WHERE job_title = 'Fleet Manager' LIMIT 1),
  NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'omar@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'BMW-9999')
  AND EXISTS (SELECT 1 FROM employees WHERE job_title = 'Fleet Manager')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'omar@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'BMW-9999' LIMIT 1)
    AND pickup_datetime = DATE_ADD(NOW(), INTERVAL 1 DAY)
  );

-- Active Booking (currently ongoing)
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'layla@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'KIA-1111' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  'Main Branch, Ramallah', 'Main Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 5, 175.00,
  'active', (SELECT user_id FROM employees WHERE job_title = 'Rental Agent' LIMIT 1),
  DATE_SUB(NOW(), INTERVAL 3 DAY)
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'layla@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'KIA-1111')
  AND EXISTS (SELECT 1 FROM employees WHERE job_title = 'Rental Agent')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'layla@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'KIA-1111' LIMIT 1)
    AND status = 'active'
  );

-- Another Active Booking
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'khalid@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'MER-2222' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Airport Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Airport Branch' LIMIT 1),
  'Airport Branch, Ramallah', 'Airport Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), 5, 450.00,
  'active', (SELECT user_id FROM employees WHERE job_title = 'Customer Service' LIMIT 1),
  DATE_SUB(NOW(), INTERVAL 2 DAY)
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'khalid@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'MER-2222')
  AND EXISTS (SELECT 1 FROM employees WHERE job_title = 'Customer Service')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'khalid@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'MER-2222' LIMIT 1)
    AND status = 'active'
  );

-- Cancelled Booking
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'ahmed@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'TOY-3333' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Downtown Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Downtown Branch' LIMIT 1),
  'Downtown Branch, Ramallah', 'Downtown Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), 3, 195.00,
  'cancelled', NULL,
  DATE_SUB(NOW(), INTERVAL 5 DAY)
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'ahmed@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'TOY-3333')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'ahmed@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'TOY-3333' LIMIT 1)
    AND status = 'cancelled'
  );

-- Another Cancelled Booking
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  (SELECT id FROM users WHERE email = 'sara@customer.com' LIMIT 1),
  (SELECT id FROM cars WHERE plate_number = 'NIS-4444' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  (SELECT id FROM locations WHERE name = 'Main Branch' LIMIT 1),
  'Main Branch, Ramallah', 'Main Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 13 DAY), 3, 165.00,
  'cancelled', NULL,
  DATE_SUB(NOW(), INTERVAL 3 DAY)
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'sara@customer.com')
  AND EXISTS (SELECT 1 FROM cars WHERE plate_number = 'NIS-4444')
  AND NOT EXISTS (
    SELECT 1 FROM bookings 
    WHERE customer_id = (SELECT id FROM users WHERE email = 'sara@customer.com' LIMIT 1)
    AND car_id = (SELECT id FROM cars WHERE plate_number = 'NIS-4444' LIMIT 1)
    AND status = 'cancelled'
    AND pickup_datetime = DATE_ADD(NOW(), INTERVAL 10 DAY)
  );

-- ===============================
-- SUMMARY
-- ===============================
SELECT 'Sample Data Inserted Successfully!' AS Status;
SELECT COUNT(*) AS 'Total Locations' FROM locations;
SELECT COUNT(*) AS 'Total Cars' FROM cars;
SELECT COUNT(*) AS 'Total Users' FROM users;
SELECT COUNT(*) AS 'Total Employees' FROM employees;
SELECT COUNT(*) AS 'Total Wallets' FROM wallets;

-- ===============================
-- VERIFICATION QUERIES
-- ===============================
-- Check if manager exists (should be only 1)
SELECT 'Manager Check' AS Info, COUNT(*) AS ManagerCount 
FROM users 
WHERE role = 'manager';

-- Check all users
SELECT id, name, email, role, is_active 
FROM users 
ORDER BY role, name;

-- Check employees
SELECT u.id, u.name, u.email, e.job_title, e.hire_date
FROM users u
INNER JOIN employees e ON u.id = e.user_id;

-- Check bookings by status (for statistics verification)
SELECT 
  'Total Bookings' AS Type, COUNT(*) AS Count FROM bookings
UNION ALL
SELECT 'Active Bookings', COUNT(*) FROM bookings WHERE status = 'active'
UNION ALL
SELECT 'Cancelled Bookings', COUNT(*) FROM bookings WHERE status = 'cancelled'
UNION ALL
SELECT 'Confirmed Bookings', COUNT(*) FROM bookings WHERE status = 'confirmed'
UNION ALL
SELECT 'Pending Bookings', COUNT(*) FROM bookings WHERE status = 'pending';
