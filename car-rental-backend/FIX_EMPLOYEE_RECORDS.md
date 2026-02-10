# Fix: Employee Assignment Returns 0

## Problem

The assignment endpoint returns 0 because:
- **Users with role='employee' exist** in the `users` table
- **But `employees` table is empty** (no employee records)
- The assignment service queries the `employees` table, which is empty

## Root Cause

The `employees` table is separate from the `users` table. When you create a user with role='employee', you also need to create a corresponding record in the `employees` table.

## Solution

### Step 1: Create Employee Records

**Option A: Use API Endpoint (Recommended)**
```
POST http://localhost:8080/api/bookings/create-employee-records
Headers:
  Authorization: Bearer {your_jwt_token}
```

This will:
- Find all users with role='employee'
- Create employee records for those that don't have one
- Return count of created records

**Option B: Use SQL**
```sql
-- Create employee records for users with role='employee'
INSERT INTO employees (user_id, job_title, hire_date)
SELECT 
    id AS user_id,
    'Employee' AS job_title,
    CURDATE() AS hire_date
FROM users
WHERE role = 'employee'
  AND id NOT IN (SELECT user_id FROM employees);
```

### Step 2: Verify Employee Records Created

```sql
-- Check employees table
SELECT 
    e.user_id,
    u.name,
    u.email,
    e.job_title
FROM employees e
JOIN users u ON e.user_id = u.id;
```

### Step 3: Assign Employees to Bookings

Now run the assignment endpoint:
```
POST http://localhost:8080/api/bookings/assign-employees
Headers:
  Authorization: Bearer {your_jwt_token}
```

**Expected Response**:
```json
{
  "message": "Employees assignment completed",
  "assignedCount": 5,
  "failedCount": 0,
  "totalUnassigned": 5,
  "employeeCount": 3
}
```

## Complete Fix Flow

1. **Create employee records**:
   ```
   POST /api/bookings/create-employee-records
   ```

2. **Assign employees to bookings**:
   ```
   POST /api/bookings/assign-employees
   ```

3. **Verify**:
   ```sql
   SELECT COUNT(*) 
   FROM bookings 
   WHERE assigned_employee_id IS NOT NULL;
   ```

## Why This Happens

When you register a user via `/api/auth/register` with role='employee':
- User record is created in `users` table ✅
- Employee record is NOT automatically created in `employees` table ❌

The `employees` table needs to be populated separately.

## Future Prevention

For new employee registrations, you can:
1. Auto-create employee record in the registration endpoint
2. Or use the `create-employee-records` endpoint periodically

## Diagnostic Queries

Run `DIAGNOSE_EMPLOYEE_ASSIGNMENT.sql` to check:
- How many employees exist
- How many bookings need assignment
- If employee records are missing
