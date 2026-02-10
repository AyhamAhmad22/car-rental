-- ===============================
-- ADD ACTIVE BOOKINGS (SIMPLE VERSION)
-- ===============================
-- This is a simpler approach that will definitely work
-- Run this to add 2 active bookings

USE car_rental_db;

-- First, let's see what we have to work with
SELECT '=== AVAILABLE DATA ===' AS Info;
SELECT 'Customers:' AS Type, COUNT(*) AS Count FROM users WHERE role = 'customer';
SELECT 'Available Cars:' AS Type, COUNT(*) AS Count FROM cars WHERE status = 'available';
SELECT 'Locations:' AS Type, COUNT(*) AS Count FROM locations WHERE is_active = 1;
SELECT 'Employees:' AS Type, COUNT(*) AS Count FROM employees;

-- Show first customer
SELECT 'First Customer:' AS Info, id, name, email FROM users WHERE role = 'customer' LIMIT 1;
-- Show first available car
SELECT 'First Available Car:' AS Info, id, brand, model, plate_number FROM cars WHERE status = 'available' LIMIT 1;
-- Show first location
SELECT 'First Location:' AS Info, id, name FROM locations WHERE is_active = 1 LIMIT 1;
-- Show first employee
SELECT 'First Employee:' AS Info, user_id FROM employees LIMIT 1;

-- ===============================
-- ADD ACTIVE BOOKING 1
-- ===============================
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
)
SELECT 
  (SELECT id FROM users WHERE role = 'customer' LIMIT 1) AS customer_id,
  (SELECT id FROM cars WHERE status = 'available' LIMIT 1) AS car_id,
  (SELECT id FROM locations WHERE is_active = 1 LIMIT 1) AS pickup_location_id,
  (SELECT id FROM locations WHERE is_active = 1 LIMIT 1) AS dropoff_location_id,
  'Main Branch, Ramallah' AS pickup_location_text,
  'Main Branch, Ramallah' AS dropoff_location_text,
  DATE_SUB(NOW(), INTERVAL 2 DAY) AS pickup_datetime,
  DATE_ADD(NOW(), INTERVAL 3 DAY) AS return_datetime,
  5 AS total_days,
  175.00 AS total_price,
  'active' AS status,
  (SELECT user_id FROM employees LIMIT 1) AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 3 DAY) AS created_at
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'active' 
  AND customer_id = (SELECT id FROM users WHERE role = 'customer' LIMIT 1)
  AND car_id = (SELECT id FROM cars WHERE status = 'available' LIMIT 1)
  AND pickup_datetime = DATE_SUB(NOW(), INTERVAL 2 DAY)
);

-- ===============================
-- ADD ACTIVE BOOKING 2
-- ===============================
-- Use different customer and car to avoid conflicts
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
)
SELECT 
  (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 1) AS customer_id,
  (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 1) AS car_id,
  (SELECT id FROM locations WHERE is_active = 1 ORDER BY id LIMIT 1 OFFSET 1) AS pickup_location_id,
  (SELECT id FROM locations WHERE is_active = 1 ORDER BY id LIMIT 1 OFFSET 1) AS dropoff_location_id,
  'Airport Branch, Ramallah' AS pickup_location_text,
  'Airport Branch, Ramallah' AS dropoff_location_text,
  DATE_SUB(NOW(), INTERVAL 1 DAY) AS pickup_datetime,
  DATE_ADD(NOW(), INTERVAL 4 DAY) AS return_datetime,
  5 AS total_days,
  250.00 AS total_price,
  'active' AS status,
  (SELECT user_id FROM employees ORDER BY user_id LIMIT 1 OFFSET 1) AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 2 DAY) AS created_at
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'active' 
  AND customer_id = (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 1)
  AND car_id = (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 1)
  AND pickup_datetime = DATE_SUB(NOW(), INTERVAL 1 DAY)
);

-- ===============================
-- VERIFY ACTIVE BOOKINGS
-- ===============================
SELECT '=== ACTIVE BOOKINGS CHECK ===' AS Status;

SELECT 
    'Active Bookings' AS Type, 
    COUNT(*) AS Count 
FROM bookings 
WHERE status = 'active';

-- Show active bookings details
SELECT 
    b.id,
    u.name AS customer_name,
    c.brand,
    c.model,
    c.plate_number,
    b.status,
    b.pickup_datetime,
    b.return_datetime,
    b.total_price,
    b.assigned_employee_id
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
LEFT JOIN cars c ON b.car_id = c.id
WHERE b.status = 'active'
ORDER BY b.created_at DESC;
