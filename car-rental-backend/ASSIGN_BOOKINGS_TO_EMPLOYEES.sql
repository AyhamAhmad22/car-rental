-- ===============================
-- ASSIGN EXISTING BOOKINGS TO EMPLOYEES
-- ===============================
-- This script assigns existing bookings to employees
-- Run this in MySQL Workbench after ensuring employees exist

USE car_rental_db;

-- ===============================
-- STEP 1: Check current state
-- ===============================
-- See how many bookings are unassigned
SELECT 
    COUNT(*) AS total_bookings,
    COUNT(assigned_employee_id) AS assigned_bookings,
    COUNT(*) - COUNT(assigned_employee_id) AS unassigned_bookings
FROM bookings;

-- See bookings with their assigned employees (if any)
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
ORDER BY b.created_at DESC
LIMIT 10;

-- ===============================
-- STEP 2: Get available employees
-- ===============================
-- List all employees
SELECT 
    e.user_id,
    u.name,
    u.email,
    COUNT(b.id) AS assigned_bookings_count
FROM employees e
JOIN users u ON e.user_id = u.id
LEFT JOIN bookings b ON b.assigned_employee_id = e.user_id
GROUP BY e.user_id, u.name, u.email
ORDER BY assigned_bookings_count ASC, e.user_id ASC;

-- ===============================
-- STEP 3: Assign bookings to employees
-- ===============================
-- Strategy: Round-robin assignment based on booking ID
-- This ensures even distribution of bookings among employees

-- First, get the employee IDs
SET @employee_count = (SELECT COUNT(*) FROM employees);
SET @employee_ids = (SELECT GROUP_CONCAT(user_id ORDER BY user_id) FROM employees);

-- Assign bookings using modulo operation
-- This distributes bookings evenly among employees
UPDATE bookings b
SET assigned_employee_id = (
    SELECT user_id 
    FROM employees 
    ORDER BY user_id 
    LIMIT 1 
    OFFSET (b.id % @employee_count)
)
WHERE assigned_employee_id IS NULL
  AND @employee_count > 0;

-- ===============================
-- STEP 4: Alternative - Assign specific bookings to specific employee
-- ===============================
-- If you want to assign bookings to mohammed@employee.com specifically:

-- Get mohammed's user_id
SET @mohammed_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com' AND role = 'employee');

-- Assign first 5 unassigned bookings to mohammed
UPDATE bookings
SET assigned_employee_id = @mohammed_id
WHERE assigned_employee_id IS NULL
  AND @mohammed_id IS NOT NULL
ORDER BY created_at ASC
LIMIT 5;

-- ===============================
-- STEP 5: Assign confirmed/active bookings to employees
-- ===============================
-- Assign confirmed and active bookings to employees (round-robin)
UPDATE bookings b
SET assigned_employee_id = (
    SELECT user_id 
    FROM employees 
    ORDER BY user_id 
    LIMIT 1 
    OFFSET (b.id % (SELECT COUNT(*) FROM employees))
)
WHERE assigned_employee_id IS NULL
  AND b.status IN ('confirmed', 'active')
  AND (SELECT COUNT(*) FROM employees) > 0;

-- ===============================
-- STEP 6: Verify assignments
-- ===============================
-- Check assignments by employee
SELECT 
    e.user_id,
    u.name AS employee_name,
    u.email AS employee_email,
    COUNT(b.id) AS assigned_bookings,
    SUM(CASE WHEN b.status = 'pending' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN b.status = 'confirmed' THEN 1 ELSE 0 END) AS confirmed_count,
    SUM(CASE WHEN b.status = 'active' THEN 1 ELSE 0 END) AS active_count,
    SUM(CASE WHEN b.status = 'completed' THEN 1 ELSE 0 END) AS completed_count,
    SUM(CASE WHEN b.status = 'cancelled' THEN 1 ELSE 0 END) AS cancelled_count
FROM employees e
JOIN users u ON e.user_id = u.id
LEFT JOIN bookings b ON b.assigned_employee_id = e.user_id
GROUP BY e.user_id, u.name, u.email
ORDER BY assigned_bookings DESC;

-- Check unassigned bookings (should be 0 or minimal)
SELECT 
    COUNT(*) AS unassigned_count,
    GROUP_CONCAT(status) AS statuses
FROM bookings
WHERE assigned_employee_id IS NULL
GROUP BY status;

-- ===============================
-- STEP 7: Assign all remaining bookings (if any)
-- ===============================
-- Final assignment for any remaining unassigned bookings
UPDATE bookings b
SET assigned_employee_id = (
    SELECT user_id 
    FROM employees 
    ORDER BY user_id 
    LIMIT 1 
    OFFSET (b.id % (SELECT COUNT(*) FROM employees))
)
WHERE assigned_employee_id IS NULL
  AND (SELECT COUNT(*) FROM employees) > 0;

-- ===============================
-- FINAL VERIFICATION
-- ===============================
-- Verify mohammed@employee.com has bookings assigned
SELECT 
    b.id,
    b.status,
    u.name AS customer_name,
    c.brand,
    c.model,
    b.pickup_datetime,
    b.return_datetime
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
WHERE b.assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com')
ORDER BY b.created_at DESC;

-- Count bookings for mohammed
SELECT 
    COUNT(*) AS mohammed_bookings_count
FROM bookings
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
