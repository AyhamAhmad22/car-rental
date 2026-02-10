# Debug Employee Bookings Empty Issue

## Quick Fix Steps

### Step 1: Assign Employees to Existing Bookings

**Option A: Use API Endpoint (Recommended)**
```
POST http://localhost:8080/api/bookings/assign-employees
Headers:
  Authorization: Bearer {your_jwt_token}
```

**Option B: Use SQL Script**
```sql
SOURCE ASSIGN_BOOKINGS_TO_EMPLOYEES.sql;
```

### Step 2: Verify Assignment

```sql
-- Check if bookings are assigned
SELECT 
    COUNT(*) AS total_bookings,
    COUNT(assigned_employee_id) AS assigned_bookings,
    COUNT(*) - COUNT(assigned_employee_id) AS unassigned_bookings
FROM bookings
WHERE status IN ('confirmed', 'active');
```

### Step 3: Check Employee Has Bookings

```sql
-- For mohammed@employee.com
SELECT COUNT(*) 
FROM bookings 
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
```

## Debugging Checklist

### 1. Check Backend Logs

When employee logs in and opens bookings page, check backend console for:
- `EmployeeAssignmentService: Found X employees`
- `EmployeeAssignmentService: Assigned employee X to booking Y`
- Any error messages

### 2. Check Flutter Console

When opening Employee Bookings screen, check Flutter console for:
- `Calling GET /api/bookings/employee...`
- `Employee bookings response status: 200`
- `Parsed X employee bookings`
- Any error messages

### 3. Verify Database

```sql
-- Check employees exist
SELECT COUNT(*) FROM employees;

-- Check bookings with assigned employees
SELECT 
    b.id,
    b.status,
    b.assigned_employee_id,
    u.name AS employee_name
FROM bookings b
LEFT JOIN users u ON b.assigned_employee_id = u.id
WHERE b.status IN ('confirmed', 'active')
ORDER BY b.created_at DESC;
```

### 4. Test API Directly

Use Postman to test:
```
GET http://localhost:8080/api/bookings/employee
Headers:
  Authorization: Bearer {employee_jwt_token}
```

**Expected**: List of bookings assigned to that employee

## Common Issues

### Issue 1: No Employees in Database
**Symptom**: Backend log shows "No employees found"
**Fix**: Create employees via Postman or registration

### Issue 2: Bookings Not Assigned
**Symptom**: `assigned_employee_id` is NULL for all bookings
**Fix**: Run `POST /api/bookings/assign-employees` endpoint

### Issue 3: Wrong Employee ID
**Symptom**: Employee sees no bookings but bookings exist
**Fix**: Verify JWT token contains correct user ID:
```sql
-- Get employee user ID
SELECT id FROM users WHERE email = 'mohammed@employee.com';
```

### Issue 4: Bookings Status Not Confirmed/Active
**Symptom**: Bookings exist but not assigned
**Fix**: Only `confirmed` and `active` bookings are assigned. Update status:
```sql
UPDATE bookings 
SET status = 'confirmed' 
WHERE status = 'pending' AND id IN (...);
```

## Testing Flow

1. **Create a new booking as customer**
2. **Make payment** → Should auto-assign employee
3. **Login as employee** → Should see booking
4. **If not visible**:
   - Check backend logs
   - Check Flutter console
   - Run assignment endpoint
   - Verify database

## Next Steps After Fix

Once bookings are assigned:
1. ✅ Employee can see bookings in their list
2. ✅ Employee can check in/check out
3. ✅ New bookings automatically get assigned
4. ✅ No manual SQL needed for future bookings
