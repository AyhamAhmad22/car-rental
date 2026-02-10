# Fix Existing Bookings - Assign Employees

## Problem

Employee bookings page is still empty because:
- Existing bookings in database don't have `assigned_employee_id` set
- Automatic assignment only works for NEW bookings/payments
- Need to backfill existing bookings

## Solution

### Option 1: Use the New API Endpoint (Recommended)

**Endpoint**: `POST /api/bookings/assign-employees`

**What it does**:
- Finds all bookings with status `confirmed` or `active` that don't have employees assigned
- Automatically assigns employees using the least-bookings strategy
- Returns count of assigned bookings

**How to use**:

1. **Using Postman**:
   ```
   POST http://localhost:8080/api/bookings/assign-employees
   Headers:
     Authorization: Bearer {your_token}
   ```

2. **Using curl**:
   ```bash
   curl -X POST http://localhost:8080/api/bookings/assign-employees \
     -H "Authorization: Bearer YOUR_TOKEN"
   ```

**Expected Response**:
```json
{
  "message": "Employees assigned to existing bookings",
  "assignedCount": 5,
  "totalUnassigned": 5
}
```

### Option 2: Use SQL Script (One-time)

Run the SQL script to assign existing bookings:
```sql
SOURCE ASSIGN_BOOKINGS_TO_EMPLOYEES.sql;
```

## Verification

After running the fix, verify:

1. **Check bookings are assigned**:
   ```sql
   SELECT COUNT(*) 
   FROM bookings 
   WHERE assigned_employee_id IS NOT NULL;
   ```

2. **Check specific employee**:
   ```sql
   SELECT COUNT(*) 
   FROM bookings 
   WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
   ```

3. **Login as employee**:
   - Login with `mohammed@employee.com` / `password123`
   - Navigate to Employee Bookings
   - Should see assigned bookings

## Why This Happened

- Automatic assignment was only implemented for NEW bookings
- Existing bookings created before the fix don't have employees assigned
- This endpoint fixes existing data

## Future Bookings

All NEW bookings will automatically get employees assigned when:
- Payment is created (booking status → confirmed)
- Status is updated to confirmed/active
- Booking is created with confirmed/active status

No manual intervention needed for new bookings!
