# Quick Database Check Queries

Simple SQL queries to verify users are saved in the database.

---

## ✅ Quick Check - All Users

**Run this first to see all users:**

```sql
SELECT id, name, email, role, is_active, created_at 
FROM users 
ORDER BY created_at DESC;
```

**What to look for:**
- Your new user should appear at the top (most recent)
- `role` should be `customer` or `employee`
- `is_active` should be `1`
- `created_at` should show today's date/time

---

## ✅ Check Specific User by Email

**Replace `'your-email@example.com'` with the actual email:**

```sql
SELECT * FROM users WHERE email = 'your-email@example.com';
```

**What to look for:**
- Should return 1 row
- All fields should be filled (except phone if not provided)
- `password_hash` should NOT be NULL

---

## ✅ Check Customer Registration

**See all customers:**

```sql
SELECT id, name, email, phone, created_at 
FROM users 
WHERE role = 'customer' 
ORDER BY created_at DESC;
```

---

## ✅ Check Employee Creation

**See all employees with their job details:**

```sql
SELECT 
    u.id,
    u.name,
    u.email,
    u.phone,
    e.job_title,
    e.hire_date,
    u.created_at
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee'
ORDER BY u.created_at DESC;
```

**What to look for:**
- Employee should appear in `users` table
- Employee should have a matching record in `employees` table
- `job_title` should be set (defaults to "Employee")
- `hire_date` should be set (defaults to today)

---

## ✅ Verify Employee Record Exists

**Check if employee has a record in employees table:**

```sql
SELECT * FROM employees ORDER BY hire_date DESC;
```

**What to look for:**
- Every employee user should have a row here
- `user_id` should match a user's `id` from `users` table

---

## ✅ Check Password is Set

**Verify password hash exists:**

```sql
SELECT 
    id,
    name,
    email,
    role,
    CASE 
        WHEN password_hash IS NULL THEN '❌ NO PASSWORD'
        WHEN LENGTH(password_hash) < 50 THEN '❌ INVALID'
        ELSE '✅ OK'
    END as password_status
FROM users
WHERE role IN ('customer', 'employee')
ORDER BY created_at DESC
LIMIT 10;
```

**What to look for:**
- All should show `✅ OK`
- If you see `❌ NO PASSWORD`, the user cannot login

---

## ✅ Complete Verification Query

**Run this to see everything at once:**

```sql
SELECT 
    u.id,
    u.name,
    u.email,
    u.role,
    u.is_active,
    u.created_at,
    CASE 
        WHEN u.role = 'employee' AND e.user_id IS NULL THEN '❌ MISSING EMPLOYEE RECORD'
        WHEN u.role = 'employee' THEN CONCAT('✅ Job: ', e.job_title)
        ELSE '✅ Customer'
    END as status,
    CASE 
        WHEN u.password_hash IS NULL THEN '❌ NO PASSWORD'
        ELSE '✅ OK'
    END as password_status
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
ORDER BY u.created_at DESC
LIMIT 20;
```

---

## Step-by-Step Testing

### After Creating a Customer:

1. **Run this query:**
   ```sql
   SELECT * FROM users WHERE email = 'customer-email@example.com';
   ```

2. **Verify:**
   - ✅ Returns 1 row
   - ✅ `role` = `'customer'`
   - ✅ `is_active` = `1`
   - ✅ `password_hash` is NOT NULL
   - ✅ `created_at` is recent

---

### After Creating an Employee:

1. **Check user exists:**
   ```sql
   SELECT * FROM users WHERE email = 'employee-email@example.com';
   ```

2. **Check employee record exists:**
   ```sql
   SELECT * FROM employees 
   WHERE user_id = (SELECT id FROM users WHERE email = 'employee-email@example.com');
   ```

3. **Verify both:**
   - ✅ User exists with `role` = `'employee'`
   - ✅ Employee record exists with `job_title` and `hire_date`

---

## Common Issues

### ❌ User Not Found

**Query:**
```sql
SELECT * FROM users WHERE email = 'your-email@example.com';
```

**If returns 0 rows:**
- Check backend logs for errors
- Verify registration was successful
- Check if email was typed correctly

---

### ❌ Employee User Exists But No Employee Record

**Query:**
```sql
SELECT u.*, e.*
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee' AND e.user_id IS NULL;
```

**If returns rows:**
- Those employees need their records created
- Use endpoint: `POST /api/bookings/create-employee-records`

---

### ❌ Password Not Set

**Query:**
```sql
SELECT id, email, password_hash 
FROM users 
WHERE email = 'your-email@example.com';
```

**If `password_hash` is NULL:**
- User cannot login
- User must be recreated

---

## Quick Copy-Paste Queries

### For Customers:
```sql
-- See all customers
SELECT id, name, email, created_at FROM users WHERE role = 'customer' ORDER BY created_at DESC;

-- Check specific customer
SELECT * FROM users WHERE email = 'customer@example.com';
```

### For Employees:
```sql
-- See all employees with details
SELECT u.id, u.name, u.email, e.job_title, e.hire_date 
FROM users u 
LEFT JOIN employees e ON u.id = e.user_id 
WHERE u.role = 'employee' 
ORDER BY u.created_at DESC;

-- Check specific employee
SELECT u.*, e.* 
FROM users u 
LEFT JOIN employees e ON u.id = e.user_id 
WHERE u.email = 'employee@example.com';
```

---

## Summary

**Most Important Query - Run This First:**

```sql
SELECT id, name, email, role, is_active, created_at 
FROM users 
ORDER BY created_at DESC 
LIMIT 10;
```

This shows the 10 most recent users. Your newly created user should be at the top!
