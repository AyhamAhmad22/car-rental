-- ===============================
-- ADD ACTIVE BOOKINGS (FINAL SIMPLE VERSION)
-- ===============================
-- This will definitely add 2 active bookings
-- Run this after you've verified you have customers, cars, and employees

USE car_rental_db;

-- ===============================
-- ACTIVE BOOKING 1
-- ===============================
INSERT INTO bookings (
  customer_id, 
  car_id, 
  pickup_location_id, 
  dropoff_location_id,
  pickup_location_text, 
  dropoff_location_text,
  pickup_datetime, 
  return_datetime, 
  total_days, 
  total_price,
  status, 
  assigned_employee_id, 
  created_at
)
SELECT 
  u.id AS customer_id,
  c.id AS car_id,
  l.id AS pickup_location_id,
  l.id AS dropoff_location_id,
  'Main Branch, Ramallah',
  'Main Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 2 DAY),
  DATE_ADD(NOW(), INTERVAL 3 DAY),
  5,
  175.00,
  'active',
  e.user_id AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM users u
CROSS JOIN cars c
CROSS JOIN locations l
CROSS JOIN employees e
WHERE u.role = 'customer'
  AND c.status = 'available'
  AND l.is_active = 1
  AND NOT EXISTS (
    SELECT 1 FROM bookings b
    WHERE b.customer_id = u.id
      AND b.car_id = c.id
      AND b.status = 'active'
      AND b.pickup_datetime = DATE_SUB(NOW(), INTERVAL 2 DAY)
  )
LIMIT 1;

-- ===============================
-- ACTIVE BOOKING 2
-- ===============================
INSERT INTO bookings (
  customer_id, 
  car_id, 
  pickup_location_id, 
  dropoff_location_id,
  pickup_location_text, 
  dropoff_location_text,
  pickup_datetime, 
  return_datetime, 
  total_days, 
  total_price,
  status, 
  assigned_employee_id, 
  created_at
)
SELECT 
  u.id AS customer_id,
  c.id AS car_id,
  l.id AS pickup_location_id,
  l.id AS dropoff_location_id,
  'Airport Branch, Ramallah',
  'Airport Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 1 DAY),
  DATE_ADD(NOW(), INTERVAL 4 DAY),
  5,
  250.00,
  'active',
  e.user_id AS assigned_employee_id,
  DATE_SUB(NOW(), INTERVAL 2 DAY)
FROM users u
CROSS JOIN cars c
CROSS JOIN locations l
CROSS JOIN employees e
WHERE u.role = 'customer'
  AND c.status = 'available'
  AND l.is_active = 1
  AND u.id NOT IN (SELECT customer_id FROM bookings WHERE status = 'active' AND customer_id = u.id)
  AND c.id NOT IN (SELECT car_id FROM bookings WHERE status = 'active' AND car_id = c.id)
  AND NOT EXISTS (
    SELECT 1 FROM bookings b
    WHERE b.customer_id = u.id
      AND b.car_id = c.id
      AND b.status = 'active'
      AND b.pickup_datetime = DATE_SUB(NOW(), INTERVAL 1 DAY)
  )
LIMIT 1;

-- ===============================
-- VERIFY RESULTS
-- ===============================
SELECT '=== VERIFICATION ===' AS Status;

SELECT 
    'Active Bookings' AS Type, 
    COUNT(*) AS Count 
FROM bookings 
WHERE status = 'active';

SELECT 
    b.id,
    u.name AS customer_name,
    c.brand,
    c.model,
    c.plate_number,
    b.status,
    DATE_FORMAT(b.pickup_datetime, '%Y-%m-%d %H:%i:%s') AS pickup_datetime,
    DATE_FORMAT(b.return_datetime, '%Y-%m-%d %H:%i:%s') AS return_datetime,
    b.total_price
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
LEFT JOIN cars c ON b.car_id = c.id
WHERE b.status = 'active'
ORDER BY b.created_at DESC;
