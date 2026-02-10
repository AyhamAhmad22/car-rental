-- ===============================
-- DATABASE STATUS CHECK
-- ===============================
-- Run this query to see what data you have
-- Copy the results and show them to me

USE car_rental_db;

-- ===============================
-- 1. CHECK USERS
-- ===============================
SELECT '=== USERS ===' AS Section;

SELECT 
    'Manager' AS UserType,
    COUNT(*) AS Count,
    GROUP_CONCAT(email) AS Emails
FROM users 
WHERE role = 'manager'

UNION ALL

SELECT 
    'Employees' AS UserType,
    COUNT(*) AS Count,
    GROUP_CONCAT(email) AS Emails
FROM users 
WHERE role = 'employee'

UNION ALL

SELECT 
    'Customers' AS UserType,
    COUNT(*) AS Count,
    GROUP_CONCAT(email) AS Emails
FROM users 
WHERE role = 'customer';

-- Detailed Users List
SELECT '=== DETAILED USERS ===' AS Section;
SELECT id, name, email, role, phone, is_active, created_at
FROM users
ORDER BY role, name;

-- ===============================
-- 2. CHECK EMPLOYEES TABLE
-- ===============================
SELECT '=== EMPLOYEES TABLE ===' AS Section;
SELECT 
    e.user_id,
    u.name,
    u.email,
    e.job_title,
    e.hire_date
FROM employees e
INNER JOIN users u ON e.user_id = u.id
ORDER BY e.job_title;

-- Check if employees table has data
SELECT 
    'Employees Table Count' AS Info,
    COUNT(*) AS Count
FROM employees;

-- ===============================
-- 3. CHECK LOCATIONS
-- ===============================
SELECT '=== LOCATIONS ===' AS Section;
SELECT id, name, city, address, is_active
FROM locations
ORDER BY name;

SELECT 
    'Locations Count' AS Info,
    COUNT(*) AS Count
FROM locations;

-- ===============================
-- 4. CHECK CARS
-- ===============================
SELECT '=== CARS ===' AS Section;
SELECT 
    id,
    brand,
    model,
    year,
    plate_number,
    daily_price,
    status,
    type
FROM cars
ORDER BY brand, model;

SELECT 
    'Cars Count' AS Info,
    COUNT(*) AS Count
FROM cars;

-- ===============================
-- 5. CHECK WALLETS
-- ===============================
SELECT '=== WALLETS ===' AS Section;
SELECT 
    w.user_id,
    u.name,
    u.email,
    w.balance
FROM wallets w
INNER JOIN users u ON w.user_id = u.id
ORDER BY u.name;

SELECT 
    'Wallets Count' AS Info,
    COUNT(*) AS Count
FROM wallets;

-- ===============================
-- 6. CHECK BOOKINGS
-- ===============================
SELECT '=== BOOKINGS BY STATUS ===' AS Section;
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
WHERE status = 'cancelled'

UNION ALL

SELECT 
    'Confirmed Bookings', 
    COUNT(*) 
FROM bookings 
WHERE status = 'confirmed'

UNION ALL

SELECT 
    'Pending Bookings', 
    COUNT(*) 
FROM bookings 
WHERE status = 'pending';

-- Detailed Bookings
SELECT '=== DETAILED BOOKINGS ===' AS Section;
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
ORDER BY b.created_at DESC;

-- ===============================
-- 7. SUMMARY FOR STATISTICS
-- ===============================
SELECT '=== STATISTICS SUMMARY ===' AS Section;
SELECT 
    (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
    (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
    (SELECT COUNT(*) FROM cars) AS cars,
    (SELECT COUNT(*) FROM bookings) AS totalBookings,
    (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS activeBookings,
    (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelledBookings;

-- ===============================
-- 8. MISSING DATA CHECK
-- ===============================
SELECT '=== MISSING DATA CHECK ===' AS Section;

SELECT 
    CASE 
        WHEN (SELECT COUNT(*) FROM users WHERE role = 'manager') = 0 
        THEN '❌ MISSING: Manager account'
        ELSE '✅ Manager exists'
    END AS ManagerCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM users WHERE role = 'employee') = 0 
        THEN '❌ MISSING: Employee accounts'
        ELSE CONCAT('✅ Employees: ', (SELECT COUNT(*) FROM users WHERE role = 'employee'))
    END AS EmployeeCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM users WHERE role = 'customer') = 0 
        THEN '❌ MISSING: Customer accounts'
        ELSE CONCAT('✅ Customers: ', (SELECT COUNT(*) FROM users WHERE role = 'customer'))
    END AS CustomerCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM locations) = 0 
        THEN '❌ MISSING: Locations'
        ELSE CONCAT('✅ Locations: ', (SELECT COUNT(*) FROM locations))
    END AS LocationCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM cars) = 0 
        THEN '❌ MISSING: Cars'
        ELSE CONCAT('✅ Cars: ', (SELECT COUNT(*) FROM cars))
    END AS CarCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM bookings WHERE status = 'active') = 0 
        THEN '❌ MISSING: Active bookings'
        ELSE CONCAT('✅ Active Bookings: ', (SELECT COUNT(*) FROM bookings WHERE status = 'active'))
    END AS ActiveBookingCheck,

    CASE 
        WHEN (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') = 0 
        THEN '❌ MISSING: Cancelled bookings'
        ELSE CONCAT('✅ Cancelled Bookings: ', (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled'))
    END AS CancelledBookingCheck;
