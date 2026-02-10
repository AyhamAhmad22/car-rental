-- ===============================
-- VERIFY BOOKING DISTRIBUTION
-- ===============================
-- Check how bookings are distributed among employees

USE car_rental_db;

-- ===============================
-- 1. CHECK DISTRIBUTION
-- ===============================
SELECT 
    e.user_id,
    u.name AS employee_name,
    u.email AS employee_email,
    COUNT(b.id) AS assigned_bookings_count
FROM employees e
JOIN users u ON e.user_id = u.id
LEFT JOIN bookings b ON b.assigned_employee_id = e.user_id
GROUP BY e.user_id, u.name, u.email
ORDER BY assigned_bookings_count DESC, u.name;

-- ===============================
-- 2. CHECK MOHAMMED'S BOOKINGS
-- ===============================
SELECT 
    b.id AS booking_id,
    b.status,
    u.name AS customer_name,
    c.brand,
    c.model,
    b.pickup_datetime,
    b.return_datetime,
    b.total_price
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
WHERE b.assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com')
ORDER BY b.created_at DESC;

-- ===============================
-- 3. SUMMARY
-- ===============================
SELECT 
    'Total Employees' AS Info,
    COUNT(*) AS Count
FROM employees

UNION ALL

SELECT 
    'Total Bookings',
    COUNT(*)
FROM bookings

UNION ALL

SELECT 
    'Assigned Bookings',
    COUNT(*)
FROM bookings
WHERE assigned_employee_id IS NOT NULL

UNION ALL

SELECT 
    'Mohammed Bookings',
    COUNT(*)
FROM bookings
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');

-- ===============================
-- 4. EXPECTED DISTRIBUTION
-- ===============================
-- If you have 4 employees and 4 bookings:
-- Each employee should have 1 booking (even distribution)
-- This is CORRECT behavior!

-- If you want mohammed to have more bookings:
-- 1. Create more bookings
-- 2. Or manually assign more to mohammed:
--    UPDATE bookings 
--    SET assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com')
--    WHERE assigned_employee_id IS NULL
--    LIMIT 2;
