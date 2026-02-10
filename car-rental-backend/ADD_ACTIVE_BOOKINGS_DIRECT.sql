-- ===============================
-- ADD ACTIVE BOOKINGS (DIRECT INSERT)
-- ===============================
-- This version directly inserts active bookings
-- It will work even if some data is missing

USE car_rental_db;

-- ===============================
-- METHOD 1: Direct INSERT with variables
-- ===============================

-- Get IDs first
SET @customer1 = (SELECT id FROM users WHERE role = 'customer' LIMIT 1);
SET @customer2 = (SELECT id FROM users WHERE role = 'customer' ORDER BY id LIMIT 1 OFFSET 1);
SET @car1 = (SELECT id FROM cars WHERE status = 'available' LIMIT 1);
SET @car2 = (SELECT id FROM cars WHERE status = 'available' ORDER BY id LIMIT 1 OFFSET 1);
SET @location1 = (SELECT id FROM locations WHERE is_active = 1 LIMIT 1);
SET @location2 = (SELECT id FROM locations WHERE is_active = 1 ORDER BY id LIMIT 1 OFFSET 1);
SET @employee1 = (SELECT user_id FROM employees LIMIT 1);
SET @employee2 = (SELECT user_id FROM employees ORDER BY user_id LIMIT 1 OFFSET 1);

-- Check if we have the required data
SELECT 
    @customer1 AS customer1_id,
    @customer2 AS customer2_id,
    @car1 AS car1_id,
    @car2 AS car2_id,
    @location1 AS location1_id,
    @location2 AS location2_id,
    @employee1 AS employee1_id,
    @employee2 AS employee2_id;

-- Active Booking 1
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
)
VALUES (
  @customer1,
  @car1,
  @location1,
  @location1,
  'Main Branch, Ramallah',
  'Main Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 2 DAY),
  DATE_ADD(NOW(), INTERVAL 3 DAY),
  5,
  175.00,
  'active',
  @employee1,
  DATE_SUB(NOW(), INTERVAL 3 DAY)
)
ON DUPLICATE KEY UPDATE status = 'active';

-- Active Booking 2
INSERT INTO bookings (
  customer_id, car_id, pickup_location_id, dropoff_location_id,
  pickup_location_text, dropoff_location_text,
  pickup_datetime, return_datetime, total_days, total_price,
  status, assigned_employee_id, created_at
)
VALUES (
  @customer2,
  @car2,
  COALESCE(@location2, @location1),
  COALESCE(@location2, @location1),
  'Airport Branch, Ramallah',
  'Airport Branch, Ramallah',
  DATE_SUB(NOW(), INTERVAL 1 DAY),
  DATE_ADD(NOW(), INTERVAL 4 DAY),
  5,
  250.00,
  'active',
  COALESCE(@employee2, @employee1),
  DATE_SUB(NOW(), INTERVAL 2 DAY)
)
ON DUPLICATE KEY UPDATE status = 'active';

-- ===============================
-- VERIFY
-- ===============================
SELECT '=== ACTIVE BOOKINGS ===' AS Status;
SELECT COUNT(*) AS 'Active Bookings Count' FROM bookings WHERE status = 'active';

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
WHERE b.status = 'active'
ORDER BY b.created_at DESC;
