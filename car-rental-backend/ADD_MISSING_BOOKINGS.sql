-- ===============================
-- ADD MISSING BOOKINGS
-- ===============================
-- This adds Active and Cancelled bookings to your database
-- Run this AFTER you have customers, cars, and employees
--
-- What this does:
-- - Adds 2 Active bookings (currently ongoing rentals)
-- - Adds 2 Cancelled bookings (cancelled rentals)
--
-- Requirements:
-- - At least 4 customers
-- - At least 4 cars with status='available'
-- - At least 2 locations
-- - At least 2 employees
--
-- If you get errors, make sure you have enough data!

USE car_rental_db;

-- ===============================
-- 1. ADD ACTIVE BOOKINGS (2 bookings)
-- ===============================
-- Active bookings are currently ongoing rentals

-- Active Booking 1 (using first customer, first car, first location, first employee)
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  c1.id AS customer_id,
  c2.id AS car_id,
  l1.id AS pickup_location_id,
  l1.id AS dropoff_location_id,
  'Main Branch, Ramallah', 'Main Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 5, 175.00,
  'active', 
  e1.user_id AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM (SELECT id FROM users WHERE role = 'customer' LIMIT 1) c1
CROSS JOIN (SELECT id FROM cars WHERE status = 'available' LIMIT 1) c2
CROSS JOIN (SELECT id FROM locations WHERE is_active = 1 LIMIT 1) l1
CROSS JOIN (SELECT user_id FROM employees LIMIT 1) e1
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'active' 
  AND customer_id = c1.id
  AND car_id = c2.id
);

-- Active Booking 2 (using second customer, second car, second location, second employee)
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  c1.id AS customer_id,
  c2.id AS car_id,
  l1.id AS pickup_location_id,
  l1.id AS dropoff_location_id,
  'Airport Branch, Ramallah', 'Airport Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), 5, 250.00,
  'active', 
  e1.user_id AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 2 DAY)
FROM (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 1) c1
CROSS JOIN (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 1) c2
CROSS JOIN (SELECT id FROM locations WHERE is_active = 1 ORDER BY id LIMIT 1 OFFSET 1) l1
CROSS JOIN (SELECT user_id FROM employees ORDER BY user_id LIMIT 1 OFFSET 1) e1
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'active' 
  AND customer_id = c1.id
  AND car_id = c2.id
);

-- ===============================
-- 2. ADD CANCELLED BOOKINGS (2 bookings)
-- ===============================
-- Cancelled bookings are rentals that were cancelled

-- Cancelled Booking 1
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  c1.id AS customer_id,
  c2.id AS car_id,
  l1.id AS pickup_location_id,
  l1.id AS dropoff_location_id,
  'Downtown Branch, Ramallah', 'Downtown Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), 3, 195.00,
  'cancelled', 
  NULL,
  DATE_SUB(NOW(), INTERVAL 5 DAY)
FROM (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 2) c1
CROSS JOIN (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 2) c2
CROSS JOIN (SELECT id FROM locations WHERE is_active = 1 LIMIT 1) l1
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'cancelled' 
  AND customer_id = c1.id
  AND car_id = c2.id
);

-- Cancelled Booking 2
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
) 
SELECT 
  c1.id AS customer_id,
  c2.id AS car_id,
  l1.id AS pickup_location_id,
  l1.id AS dropoff_location_id,
  'Main Branch, Ramallah', 'Main Branch, Ramallah',
  DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 13 DAY), 3, 165.00,
  'cancelled', 
  NULL,
  DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 3) c1
CROSS JOIN (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 3) c2
CROSS JOIN (SELECT id FROM locations WHERE is_active = 1 ORDER BY id LIMIT 1 OFFSET 1) l1
WHERE NOT EXISTS (
  SELECT 1 FROM bookings 
  WHERE status = 'cancelled' 
  AND customer_id = c1.id
  AND car_id = c2.id
);

-- ===============================
-- VERIFY THE BOOKINGS WERE ADDED
-- ===============================
SELECT '=== BOOKINGS ADDED ===' AS Status;

SELECT 
    'Total Bookings' AS Type, 
    COUNT(*) AS Count 
FROM bookings

UNION ALL

SELECT 
    'Active Bookings', 
    COUNT(*) 
FROM bookings 
WHERE status = 'active'

UNION ALL

SELECT 
    'Cancelled Bookings', 
    COUNT(*) 
FROM bookings 
WHERE status = 'cancelled';

-- Show the new bookings
SELECT 
    b.id,
    u.name AS customer_name,
    c.brand,
    c.model,
    c.plate_number,
    b.status,
    b.pickup_datetime,
    b.return_datetime,
    b.total_price
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
LEFT JOIN cars c ON b.car_id = c.id
WHERE b.status IN ('active', 'cancelled')
ORDER BY b.created_at DESC;
