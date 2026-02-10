# Employee Bookings Fix - Complete Solution

## Problem
When logged in as an employee (`mohammed@employee.com`), the "Employee Bookings" page was always empty, showing "No bookings assigned". Bookings existed in the database but none were linked to employees.

## Root Causes
1. **No employee assignment on booking creation**: Bookings were created without `assigned_employee_id`
2. **Frontend used wrong approach**: Frontend passed `employeeId` from storage instead of using JWT token
3. **No auto-assignment logic**: Bookings were not automatically assigned when status changed to confirmed/active

## Solution Implemented

### 1. Backend Changes

#### Created `EmployeeRepository`
- **File**: `src/main/java/com/carrental/repository/EmployeeRepository.java`
- **Purpose**: Repository interface for Employee entities
- **Methods**: `findByUserId()`, `findAll()`

#### Updated `BookingController`
- **File**: `src/main/java/com/carrental/controller/BookingController.java`
- **Changes**:
  1. **Added new endpoint**: `GET /api/bookings/employee`
     - Reads employee ID from JWT token in Authorization header
     - Returns bookings assigned to the logged-in employee
     - More secure than passing employeeId as query parameter
   
  2. **Auto-assignment on status update**: 
     - When booking status changes to `confirmed` or `active`
     - If no employee is assigned, automatically assigns to an employee
     - Uses round-robin distribution (based on booking ID modulo employee count)

  3. **Dependencies added**:
     - `EmployeeRepository`
     - `JwtUtil` (for extracting user ID from token)

### 2. Frontend Changes

#### Updated `ApiService`
- **File**: `flutter_application_1/lib/services/api_service.dart`
- **Added method**: `getEmployeeBookings()`
  - Calls `GET /api/bookings/employee`
  - Uses JWT token from headers automatically
  - No need to pass employeeId manually

#### Updated `EmployeeBookingsScreen`
- **File**: `flutter_application_1/lib/screens/manger/employee/employee_bookings_screen.dart`
- **Change**: Updated `_loadBookings()` to use `getEmployeeBookings()` instead of `getBookings(employeeId: userId)`
- **Benefit**: More secure, reads employee ID from JWT token

### 3. Database Script

#### Created `ASSIGN_BOOKINGS_TO_EMPLOYEES.sql`
- **Purpose**: Assign existing bookings to employees
- **Features**:
  - Round-robin assignment (even distribution)
  - Assigns confirmed/active bookings first
  - Verification queries included
  - Can assign specific bookings to specific employees

## How It Works Now

### For New Bookings:
1. Customer creates booking → Status: `pending`, `assigned_employee_id`: NULL
2. When status changes to `confirmed` or `active`:
   - Backend automatically assigns an employee (round-robin)
   - Employee can now see the booking in their list

### For Existing Bookings:
1. Run `ASSIGN_BOOKINGS_TO_EMPLOYEES.sql` to assign existing bookings
2. Bookings are distributed evenly among employees
3. Employee can immediately see assigned bookings

### Employee Login Flow:
1. Employee logs in → JWT token contains `userId`
2. Employee opens "Employee Bookings" screen
3. Frontend calls `GET /api/bookings/employee`
4. Backend extracts `userId` from JWT token
5. Backend queries: `findByAssignedEmployee_UserId(userId)`
6. Returns bookings assigned to that employee
7. Frontend displays bookings in list

## API Endpoints

### New Endpoint
```
GET /api/bookings/employee
Headers:
  Authorization: Bearer {jwt_token}
Response: List<BookingResponse>
```

### Updated Endpoint
```
PATCH /api/bookings/{id}/status
Body: {"status": "confirmed"}
```
- Now auto-assigns employee if status is `confirmed` or `active` and no employee assigned

## Testing Steps

### 1. Assign Existing Bookings
```sql
-- Run in MySQL Workbench
SOURCE ASSIGN_BOOKINGS_TO_EMPLOYEES.sql;
```

### 2. Verify Assignments
```sql
-- Check bookings for mohammed@employee.com
SELECT COUNT(*) 
FROM bookings 
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
```

### 3. Test in Flutter App
1. Login as `mohammed@employee.com` / `password123`
2. Navigate to "Employee Bookings" tab
3. **Expected**: See assigned bookings (not empty)
4. **Verify**: Booking details show correctly
5. **Verify**: Can check in/check out bookings

### 4. Test Auto-Assignment
1. Create a new booking as customer
2. As manager, update booking status to "confirmed"
3. **Expected**: Booking automatically assigned to an employee
4. Login as that employee
5. **Expected**: Booking appears in their list

## Database Schema

### Bookings Table
```sql
CREATE TABLE bookings (
  id BIGINT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  car_id BIGINT NOT NULL,
  assigned_employee_id BIGINT NULL,  -- Can be NULL initially
  status ENUM(...) NOT NULL,
  ...
  FOREIGN KEY (assigned_employee_id) REFERENCES employees(user_id)
);
```

### Employees Table
```sql
CREATE TABLE employees (
  user_id BIGINT PRIMARY KEY,
  job_title VARCHAR(60),
  hire_date DATE,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## Security Improvements

1. **JWT-based authentication**: Employee ID read from token, not from client
2. **No manual employeeId parameter**: Prevents employees from viewing other employees' bookings
3. **Automatic assignment**: Reduces manual errors

## Future Enhancements

1. **Smart assignment**: Assign based on employee workload, location, or expertise
2. **Reassignment**: Allow manager to reassign bookings
3. **Assignment history**: Track when and why bookings were assigned
4. **Notifications**: Notify employee when booking is assigned

## Troubleshooting

### Issue: Employee still sees no bookings

**Check 1: Verify bookings are assigned**
```sql
SELECT COUNT(*) 
FROM bookings 
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
```

**Check 2: Verify JWT token contains userId**
- Check backend logs when calling `/api/bookings/employee`
- Verify `jwtUtil.extractUserId(token)` returns correct ID

**Check 3: Verify employee exists**
```sql
SELECT u.id, u.email, u.role, e.user_id 
FROM users u 
LEFT JOIN employees e ON u.id = e.user_id 
WHERE u.email = 'mohammed@employee.com';
```

**Check 4: Run assignment script**
```sql
SOURCE ASSIGN_BOOKINGS_TO_EMPLOYEES.sql;
```

### Issue: Auto-assignment not working

**Check 1: Verify employees exist**
```sql
SELECT COUNT(*) FROM employees;
```

**Check 2: Check status update endpoint**
- Verify `PATCH /api/bookings/{id}/status` is called with `confirmed` or `active`
- Check backend logs for assignment logic

**Check 3: Verify EmployeeRepository is injected**
- Check `BookingController` has `EmployeeRepository` dependency

## Summary

✅ **Backend**: New endpoint reads employee ID from JWT token  
✅ **Backend**: Auto-assignment when status changes to confirmed/active  
✅ **Frontend**: Uses secure endpoint that reads from JWT  
✅ **Database**: SQL script to assign existing bookings  
✅ **Security**: No manual employeeId parameter needed  

**Result**: Employees can now see their assigned bookings! 🎉
