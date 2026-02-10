-- ===============================
-- DEBUG: Why "My Bookings" is Empty
-- ===============================
-- Run these queries to diagnose the issue

USE car_rental_db;

-- ===============================
-- 1. CHECK ALL BOOKINGS
-- ===============================
SELECT '=== ALL BOOKINGS ===' AS Info;
SELECT 
    b.id AS booking_id,
    b.customer_id,
    u.id AS user_id,
    u.name AS customer_name,
    u.email AS customer_email,
    u.role,
    b.car_id,
    c.brand,
    c.model,
    b.status,
    b.total_price,
    DATE(b.created_at) AS created_date,
    TIME(b.created_at) AS created_time
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
LEFT JOIN cars c ON b.car_id = c.id
ORDER BY b.created_at DESC;

-- ===============================
-- 2. CHECK FOR NULL CUSTOMER_ID
-- ===============================
SELECT '=== BOOKINGS WITH NULL CUSTOMER_ID ===' AS Info;
SELECT 
    b.id,
    b.customer_id,
    b.status,
    b.created_at
FROM bookings b
WHERE b.customer_id IS NULL;

-- ===============================
-- 3. COUNT BOOKINGS PER CUSTOMER
-- ===============================
SELECT '=== BOOKINGS COUNT PER CUSTOMER ===' AS Info;
SELECT 
    u.id AS user_id,
    u.email,
    u.name,
    COUNT(b.id) AS total_bookings,
    GROUP_CONCAT(b.id ORDER BY b.id DESC) AS booking_ids
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.role = 'customer'
GROUP BY u.id, u.email, u.name
ORDER BY total_bookings DESC, u.id;

-- ===============================
-- 4. CHECK SPECIFIC CUSTOMER (Replace email)
-- ===============================
-- Replace 'ahmed@customer.com' with your logged-in email
SELECT '=== BOOKINGS FOR SPECIFIC CUSTOMER ===' AS Info;
SELECT 
    u.id AS user_id,
    u.email,
    u.name,
    b.id AS booking_id,
    b.status,
    b.total_price,
    b.created_at
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.email = 'ahmed@customer.com'  -- CHANGE THIS TO YOUR EMAIL
ORDER BY b.created_at DESC;

-- ===============================
-- 5. CHECK MOST RECENT BOOKING
-- ===============================
SELECT '=== MOST RECENT BOOKING ===' AS Info;
SELECT 
    b.id,
    b.customer_id,
    u.email AS customer_email,
    b.car_id,
    b.status,
    b.total_price,
    b.created_at
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
ORDER BY b.id DESC
LIMIT 1;

-- ===============================
-- 6. CHECK BOOKINGS BY STATUS
-- ===============================
SELECT '=== BOOKINGS BY STATUS ===' AS Info;
SELECT 
    status,
    COUNT(*) AS count
FROM bookings
GROUP BY status
ORDER BY count DESC;

-- ===============================
-- 7. VERIFY USER EXISTS
-- ===============================
-- Replace email with your logged-in email
SELECT '=== VERIFY YOUR USER EXISTS ===' AS Info;
SELECT 
    id,
    name,
    email,
    role,
    is_active,
    created_at
FROM users
WHERE email = 'ahmed@customer.com'  -- CHANGE THIS TO YOUR EMAIL
   OR id = 1;  -- OR use your user ID

-- ===============================
-- 8. CHECK BOOKINGS FOR USER ID
-- ===============================
-- Replace 1 with your actual user ID
SELECT '=== BOOKINGS FOR USER ID ===' AS Info;
SELECT 
    b.id,
    b.customer_id,
    b.status,
    b.total_price,
    b.created_at
FROM bookings b
WHERE b.customer_id = 1  -- CHANGE THIS TO YOUR USER ID
ORDER BY b.created_at DESC;

-- ===============================
-- 9. COMPARE USER ID vs CUSTOMER_ID
-- ===============================
SELECT '=== USER ID vs CUSTOMER_ID COMPARISON ===' AS Info;
SELECT 
    u.id AS user_id,
    u.email,
    COUNT(b.id) AS bookings_count,
    GROUP_CONCAT(DISTINCT b.customer_id) AS customer_ids_in_bookings
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.role = 'customer'
GROUP BY u.id, u.email
HAVING bookings_count > 0
ORDER BY u.id;

-- ===============================
-- 10. CHECK FOR ORPHANED BOOKINGS
-- ===============================
SELECT '=== ORPHANED BOOKINGS (Customer not found) ===' AS Info;
SELECT 
    b.id,
    b.customer_id,
    b.status,
    b.created_at
FROM bookings b
WHERE b.customer_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM users u WHERE u.id = b.customer_id
  );
