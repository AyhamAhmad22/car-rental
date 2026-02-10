-- ===============================
-- DIAGNOSE EMPLOYEE ASSIGNMENT ISSUE
-- ===============================
-- Run these queries to find out why assignment returns 0

USE car_rental_db;

-- ===============================
-- 1. CHECK IF EMPLOYEES EXIST
-- ===============================
SELECT '=== EMPLOYEES CHECK ===' AS Section;

-- Check users with role='employee'
SELECT 
    'Users with role=employee' AS Info,
    COUNT(*) AS Count
FROM users 
WHERE role = 'employee';

-- Check employees table
SELECT 
    'Employees table' AS Info,
    COUNT(*) AS Count
FROM employees;

-- Detailed: Users vs Employees
SELECT 
    u.id,
    u.name,
    u.email,
    u.role,
    CASE 
        WHEN e.user_id IS NOT NULL THEN 'Has employee record'
        ELSE 'MISSING employee record'
    END AS employee_status
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee';

-- ===============================
-- 2. CHECK BOOKINGS STATUS
-- ===============================
SELECT '=== BOOKINGS STATUS ===' AS Section;

-- Count bookings by status
SELECT 
    status,
    COUNT(*) AS count,
    COUNT(assigned_employee_id) AS with_employee,
    COUNT(*) - COUNT(assigned_employee_id) AS without_employee
FROM bookings
GROUP BY status;

-- Bookings without employees
SELECT 
    id,
    status,
    assigned_employee_id,
    customer_id,
    car_id,
    created_at
FROM bookings
WHERE assigned_employee_id IS NULL
ORDER BY created_at DESC;

-- ===============================
-- 3. CHECK IF BOOKINGS CAN BE ASSIGNED
-- ===============================
SELECT '=== ASSIGNABLE BOOKINGS ===' AS Section;

-- Bookings that should be assigned (confirmed/active/pending)
SELECT 
    COUNT(*) AS assignable_count
FROM bookings
WHERE assigned_employee_id IS NULL
  AND status IN ('confirmed', 'active', 'pending');

-- Detailed list
SELECT 
    b.id,
    b.status,
    b.assigned_employee_id,
    u.name AS customer_name,
    c.brand,
    c.model
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
WHERE b.assigned_employee_id IS NULL
  AND b.status IN ('confirmed', 'active', 'pending')
ORDER BY b.created_at DESC;

-- ===============================
-- 4. VERIFY EMPLOYEE-USER RELATIONSHIP
-- ===============================
SELECT '=== EMPLOYEE-USER RELATIONSHIP ===' AS Section;

-- Check if employee.user_id matches users.id
SELECT 
    e.user_id AS employee_user_id,
    u.id AS user_id,
    u.name,
    u.email,
    u.role
FROM employees e
JOIN users u ON e.user_id = u.id;

-- ===============================
-- 5. TEST ASSIGNMENT QUERY
-- ===============================
SELECT '=== TEST ASSIGNMENT ===' AS Section;

-- Simulate what the assignment service does
-- Get first employee
SET @test_employee_id = (SELECT user_id FROM employees LIMIT 1);

SELECT 
    'Test Employee ID' AS Info,
    @test_employee_id AS employee_id;

-- Check if we can assign to a booking
SELECT 
    b.id AS booking_id,
    b.status,
    b.assigned_employee_id,
    @test_employee_id AS would_assign_to
FROM bookings b
WHERE b.assigned_employee_id IS NULL
  AND b.status IN ('confirmed', 'active', 'pending')
LIMIT 5;

-- ===============================
-- 6. SUMMARY
-- ===============================
SELECT '=== SUMMARY ===' AS Section;

SELECT 
    (SELECT COUNT(*) FROM employees) AS employees_count,
    (SELECT COUNT(*) FROM users WHERE role = 'employee') AS users_with_employee_role,
    (SELECT COUNT(*) FROM bookings WHERE assigned_employee_id IS NULL) AS unassigned_bookings,
    (SELECT COUNT(*) FROM bookings WHERE assigned_employee_id IS NULL AND status IN ('confirmed', 'active', 'pending')) AS assignable_bookings,
    (SELECT COUNT(*) FROM bookings WHERE assigned_employee_id IS NOT NULL) AS assigned_bookings;

-- ===============================
-- 7. FIX MISSING EMPLOYEE RECORDS
-- ===============================
-- If users with role='employee' exist but employees table is empty:
-- Run this to create employee records:

-- INSERT INTO employees (user_id, job_title, hire_date)
-- SELECT 
--     id AS user_id,
--     'Employee' AS job_title,
--     CURDATE() AS hire_date
-- FROM users
-- WHERE role = 'employee'
--   AND id NOT IN (SELECT user_id FROM employees);

-- ===============================
-- 8. MANUAL ASSIGNMENT TEST
-- ===============================
-- Test manual assignment:
-- UPDATE bookings
-- SET assigned_employee_id = (SELECT user_id FROM employees LIMIT 1)
-- WHERE id = (SELECT id FROM bookings WHERE assigned_employee_id IS NULL LIMIT 1);

-- Verify:
-- SELECT * FROM bookings WHERE assigned_employee_id IS NOT NULL LIMIT 1;
