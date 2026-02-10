# Verify User Creation in Database

This guide helps you verify that customers and employees created through the UI are correctly saved to the database.

---

## Backend Verification

### ✅ Logging Added

When a user is created, you'll see logs like:

#### Customer Registration
```
INFO: User registered successfully: ID=5, Name=John Doe, Email=john@example.com, Role=customer
```

#### Employee Creation
```
INFO: Employee user created successfully: ID=10, Name=Jane Smith, Email=jane@example.com
INFO: Employee record created successfully: User ID=10, JobTitle=Sales Associate, HireDate=2026-01-25
```

---

## Database Verification Queries

### 1. Check All Users (Customers + Employees + Managers)

```sql
SELECT 
    id,
    name,
    email,
    phone,
    role,
    is_active,
    created_at
FROM users
ORDER BY created_at DESC;
```

**Expected Result:**
- All users created through UI should appear here
- `role` should be either `customer` or `employee` (not `manager` for UI-created users)
- `is_active` should be `1` (true) for all new users
- `created_at` should show recent timestamp

---

### 2. Check Only Customers

```sql
SELECT 
    id,
    name,
    email,
    phone,
    role,
    is_active,
    created_at
FROM users
WHERE role = 'customer'
ORDER BY created_at DESC;
```

**Expected Result:**
- Only customers registered through the registration screen
- Should match users created via `/api/auth/register` endpoint

---

### 3. Check Only Employees

```sql
SELECT 
    u.id,
    u.name,
    u.email,
    u.phone,
    u.role,
    u.is_active,
    u.created_at,
    e.job_title,
    e.hire_date
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee'
ORDER BY u.created_at DESC;
```

**Expected Result:**
- All employees created through the manager dashboard
- Each employee should have a corresponding record in `employees` table
- `job_title` should be set (defaults to "Employee" if not provided)
- `hire_date` should be set (defaults to current date if not provided)

---

### 4. Verify Employee Record Exists

```sql
SELECT 
    e.user_id,
    e.job_title,
    e.hire_date,
    u.name,
    u.email
FROM employees e
JOIN users u ON e.user_id = u.id
ORDER BY e.hire_date DESC;
```

**Expected Result:**
- Every employee user should have a corresponding `employees` record
- `user_id` should match `users.id`
- `job_title` should not be NULL
- `hire_date` should not be NULL

---

### 5. Check Recent Users (Last 24 Hours)

```sql
SELECT 
    id,
    name,
    email,
    role,
    created_at,
    TIMESTAMPDIFF(HOUR, created_at, NOW()) as hours_ago
FROM users
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
ORDER BY created_at DESC;
```

**Expected Result:**
- Shows all users created in the last 24 hours
- `hours_ago` shows how many hours ago they were created

---

### 6. Verify User Counts by Role

```sql
SELECT 
    role,
    COUNT(*) as count,
    SUM(CASE WHEN is_active = 1 THEN 1 ELSE 0 END) as active_count
FROM users
GROUP BY role;
```

**Expected Result:**
- Shows count of users by role
- `active_count` shows how many are active

---

### 7. Check for Missing Employee Records

**Problem:** User exists with role='employee' but no employees table record

```sql
SELECT 
    u.id,
    u.name,
    u.email,
    u.role,
    u.created_at
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee' 
  AND e.user_id IS NULL;
```

**Expected Result:**
- Should return **0 rows** (no missing employee records)
- If rows are returned, those employees need their records created

**Fix Missing Records:**
```sql
-- This should be done via the backend endpoint /api/bookings/create-employee-records
-- Or manually:
INSERT INTO employees (user_id, job_title, hire_date)
SELECT id, 'Employee', CURDATE()
FROM users
WHERE role = 'employee'
  AND id NOT IN (SELECT user_id FROM employees);
```

---

### 8. Verify Password Hash is Set

```sql
SELECT 
    id,
    name,
    email,
    role,
    CASE 
        WHEN password_hash IS NULL THEN 'NO PASSWORD'
        WHEN password_hash = '' THEN 'EMPTY PASSWORD'
        ELSE 'PASSWORD SET'
    END as password_status,
    LENGTH(password_hash) as hash_length
FROM users
WHERE role IN ('customer', 'employee')
ORDER BY created_at DESC
LIMIT 10;
```

**Expected Result:**
- All users should show `PASSWORD SET`
- `hash_length` should be 60 (BCrypt hash length)

---

## Step-by-Step Verification Process

### Test Customer Registration

1. **Register a new customer** through the UI:
   - Go to Registration screen
   - Fill in: Name, Email, Password, Phone (optional)
   - Select role: "Customer"
   - Submit

2. **Check backend logs:**
   ```
   INFO: User registered successfully: ID={id}, Name={name}, Email={email}, Role=customer
   ```

3. **Verify in database:**
   ```sql
   SELECT * FROM users WHERE email = '{email}' AND role = 'customer';
   ```
   - Should return 1 row
   - `is_active` = 1
   - `password_hash` is set (not NULL)
   - `created_at` is recent

4. **Restart backend** and verify user can login

---

### Test Employee Creation

1. **Create a new employee** through the UI:
   - Login as Manager
   - Go to Employees screen
   - Click "Add Employee"
   - Fill in: Name, Email, Password, Phone (optional), Job Title (optional)
   - Submit

2. **Check backend logs:**
   ```
   INFO: Employee user created successfully: ID={id}, Name={name}, Email={email}
   INFO: Employee record created successfully: User ID={id}, JobTitle={title}, HireDate={date}
   ```

3. **Verify in database:**

   **Check users table:**
   ```sql
   SELECT * FROM users WHERE email = '{email}' AND role = 'employee';
   ```
   - Should return 1 row
   - `is_active` = 1
   - `password_hash` is set

   **Check employees table:**
   ```sql
   SELECT * FROM employees WHERE user_id = (SELECT id FROM users WHERE email = '{email}');
   ```
   - Should return 1 row
   - `job_title` is set (defaults to "Employee" if not provided)
   - `hire_date` is set (defaults to current date if not provided)

4. **Restart backend** and verify employee can login

---

## Common Issues and Solutions

### Issue 1: User Created but Not in Database

**Symptoms:**
- UI shows success message
- User cannot login
- No log entry for user creation

**Check:**
```sql
SELECT * FROM users WHERE email = '{email}';
```

**Solution:**
- Check backend logs for errors
- Verify database connection
- Check if transaction was rolled back

---

### Issue 2: Employee User Exists but No Employee Record

**Symptoms:**
- User exists in `users` table with role='employee'
- No corresponding record in `employees` table
- Employee cannot access employee features

**Check:**
```sql
SELECT u.*, e.*
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee' AND e.user_id IS NULL;
```

**Solution:**
- Use endpoint: `POST /api/bookings/create-employee-records`
- Or manually insert missing records (see query above)

---

### Issue 3: Password Not Set

**Symptoms:**
- User exists in database
- User cannot login
- Password hash is NULL or empty

**Check:**
```sql
SELECT id, email, password_hash 
FROM users 
WHERE email = '{email}';
```

**Solution:**
- User must be recreated (passwords cannot be recovered)
- Verify password encoding in backend logs

---

### Issue 4: Duplicate Email

**Symptoms:**
- Registration fails with "Email already exists"
- But user doesn't appear in list

**Check:**
```sql
SELECT * FROM users WHERE email = '{email}';
```

**Solution:**
- Email is already registered
- User may have been created previously
- Check `is_active` field - user may be inactive

---

## Verification Checklist

After creating a user through the UI:

- [ ] Backend log shows "User registered successfully" or "Employee user created successfully"
- [ ] User appears in `users` table with correct role
- [ ] `is_active` = 1
- [ ] `password_hash` is set (not NULL, length = 60)
- [ ] `created_at` timestamp is recent
- [ ] For employees: Record exists in `employees` table
- [ ] User can login after backend restart
- [ ] User appears in appropriate UI lists (customer list or employee list)

---

## Quick Verification Script

Run this SQL to get a complete overview:

```sql
-- Complete user overview
SELECT 
    u.id,
    u.name,
    u.email,
    u.role,
    u.is_active,
    u.created_at,
    CASE 
        WHEN u.role = 'employee' AND e.user_id IS NULL THEN 'MISSING EMPLOYEE RECORD'
        WHEN u.role = 'employee' THEN CONCAT('Job: ', e.job_title)
        ELSE 'N/A'
    END as employee_info,
    CASE 
        WHEN u.password_hash IS NULL THEN 'NO PASSWORD'
        WHEN LENGTH(u.password_hash) < 50 THEN 'INVALID PASSWORD'
        ELSE 'OK'
    END as password_status
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
ORDER BY u.created_at DESC
LIMIT 20;
```

---

## Summary

✅ **Customer Registration:**
- Creates record in `users` table
- Role = `customer`
- Password hash is set
- Logged: "User registered successfully"

✅ **Employee Creation:**
- Creates record in `users` table (role = `employee`)
- Creates record in `employees` table
- Password hash is set
- Logged: "Employee user created successfully" + "Employee record created successfully"

**All user creation operations are transactional and logged for verification.**
