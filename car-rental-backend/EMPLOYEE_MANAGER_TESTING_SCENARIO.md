# Complete Testing Scenario: Employee & Manager Roles

## Overview

This document provides comprehensive testing scenarios for **Employee** and **Manager** roles in the Car Rental System.

---

## Prerequisites

### 1. Backend Running
```bash
cd car-rental-backend
mvn spring-boot:run
```

### 2. Database Setup
- Database created and tables initialized
- Users created (manager, employees, customers)
- Sample data loaded (cars, locations, bookings)

### 3. Test Users Available

**Manager:**
- Email: `ali@manager.com`
- Password: `password123`

**Employee:**
- Email: `mohammed@employee.com` (or any employee email)
- Password: `password123`

**Get employee emails:**
```sql
SELECT id, name, email FROM users WHERE role = 'employee';
```

---

## Test Scenario 1: EMPLOYEE ROLE

### Step 1: Login as Employee

**Credentials:**
- Email: `mohammed@employee.com` (or any employee email from database)
- Password: `password123`

**Actions:**
1. Open Flutter app
2. Enter employee email and password
3. Click "Login"
4. **Expected:** Redirected to Employee Home Screen

**Verify:**
- ✅ Bottom navigation shows: Dashboard, Cars, Bookings, Profile
- ✅ First screen shows "Employee Bookings" (assigned bookings)
- ✅ Employee role is stored correctly

**Check Database:**
```sql
SELECT id, name, email, role, is_active 
FROM users 
WHERE email = 'mohammed@employee.com';
```
**Expected:** Role = 'employee', is_active = 1

---

### Step 2: View Assigned Bookings

**Actions:**
1. On Employee Home Screen, you should see "Employee Bookings" screen
2. **Expected:** List of bookings assigned to this employee
3. **Verify:**
   - ✅ Only bookings assigned to logged-in employee are shown
   - ✅ Booking cards display:
     - Customer name
     - Car name (brand + model)
     - Pickup date/time
     - Return date/time
     - Status badge (color-coded)
   - ✅ Refresh button works
   - ✅ Can tap on booking to see details

**Check Database:**
```sql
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
```

**Expected:** Shows bookings assigned to this employee

---

### Step 3: View Booking Details

**Actions:**
1. Tap on any assigned booking from the list
2. **Expected:** Employee Booking Details screen opens
3. **Verify:**
   - ✅ Full booking information displayed:
     - Booking ID
     - Customer name and email
     - Car details (name, type, daily price)
     - Pickup location and date/time
     - Return location and date/time
     - Total days and total price
     - Current status (with color badge)
   - ✅ Action buttons visible based on status:
     - "Check In" (if status is pending/confirmed)
     - "Check Out" (if status is active)
     - "Update Status" button

**Expected UI Elements:**
- Customer information section
- Car information section
- Booking dates section
- Status badge
- Action buttons

---

### Step 4: Check In Booking

**Actions:**
1. From Booking Details, if booking status is "pending" or "confirmed"
2. Click "Check In" button
3. **Expected:** 
   - Loading indicator appears
   - Booking status changes to "confirmed" or "active"
   - Success message shown
4. **Verify:**
   - ✅ Status updated in booking details
   - ✅ Status badge changes color
   - ✅ Success message: "Status updated successfully"
   - ✅ Navigate back to list - status updated there too

**Check Database:**
```sql
SELECT id, status 
FROM bookings 
WHERE id = [BOOKING_ID];
```
**Expected:** Status = 'confirmed' or 'active'

**API Call:**
```
PATCH http://localhost:8080/api/bookings/{bookingId}/status
Headers: Authorization: Bearer {token}
Body: {"status": "confirmed"}
```

---

### Step 5: Check Out Booking

**Actions:**
1. From Booking Details, if booking status is "active"
2. Click "Check Out" button
3. **Expected:**
   - Loading indicator appears
   - Booking status changes to "completed"
   - Success message shown
4. **Verify:**
   - ✅ Status updated to "completed"
   - ✅ Status badge shows green (completed)
   - ✅ Success message displayed
   - ✅ Booking removed from active list (if filtered)

**Check Database:**
```sql
SELECT id, status 
FROM bookings 
WHERE id = [BOOKING_ID];
```
**Expected:** Status = 'completed'

---

### Step 6: Update Booking Status Manually

**Actions:**
1. From Booking Details, click "Update Status" button
2. **Expected:** Status selection dialog or dropdown appears
3. Select new status (e.g., "cancelled", "active", "completed")
4. Click "Update" or confirm
5. **Expected:** Status updated
6. **Verify:**
   - ✅ Status changes in UI
   - ✅ Success message shown
   - ✅ Status badge updates
   - ✅ List view reflects new status

**Available Statuses:**
- `pending` - Orange badge
- `confirmed` - Blue badge
- `active` - Green badge
- `completed` - Green badge
- `cancelled` - Red badge

**Check Database:**
```sql
SELECT id, status, updated_at 
FROM bookings 
WHERE id = [BOOKING_ID];
```

---

### Step 7: Browse Cars (Employee View)

**Actions:**
1. Navigate to "Cars" tab in bottom navigation
2. **Expected:** Cars List Screen opens
3. **Verify:**
   - ✅ All cars displayed (same as customer view)
   - ✅ Can search cars
   - ✅ Can filter by type and status
   - ✅ Can view car details
   - ✅ Heart icon appears (can add to favorites)
   - ✅ Can navigate to car details

**Note:** Employees can browse cars but cannot book them (booking is customer-only feature)

---

### Step 8: View My Bookings (Employee's Personal Bookings)

**Actions:**
1. Navigate to "Bookings" tab in bottom navigation
2. **Expected:** My Bookings Screen opens
3. **Verify:**
   - ✅ Shows bookings where employee is the customer (if any)
   - ✅ Or shows empty state if employee has no personal bookings
   - ✅ Same UI as customer "My Bookings" screen

**Note:** Employees typically don't have personal bookings, but the screen should handle empty state gracefully

---

### Step 9: View Profile

**Actions:**
1. Navigate to "Profile" tab
2. **Expected:** Profile Screen opens
3. **Verify:**
   - ✅ Employee name displayed
   - ✅ Email displayed
   - ✅ Phone number displayed (if available)
   - ✅ Role shows "Employee" (capitalized)
   - ✅ Avatar letter based on name
   - ✅ Edit button visible
   - ✅ Logout button visible

**Check Profile Data:**
```sql
SELECT name, email, phone, role 
FROM users 
WHERE email = 'mohammed@employee.com';
```

---

### Step 10: Edit Profile

**Actions:**
1. From Profile screen, click "Edit" button (pencil icon)
2. **Expected:** Form fields become editable
3. Update name or phone number
4. Click "Save"
5. **Expected:**
   - Loading indicator appears
   - Success message: "Profile updated successfully"
   - Changes reflected in UI
6. **Verify:**
   - ✅ Updated name/phone shown
   - ✅ Success message displayed
   - ✅ Form becomes read-only again

**Check Database:**
```sql
SELECT name, phone 
FROM users 
WHERE email = 'mohammed@employee.com';
```
**Expected:** Updated values match what you entered

---

### Step 11: Logout

**Actions:**
1. From Profile screen, click "Logout" button
2. Confirm logout if prompted
3. **Expected:** Redirected to Login Screen
4. **Verify:**
   - ✅ Login form displayed
   - ✅ No user data in session
   - ✅ Can login again with same or different credentials

---

## Test Scenario 2: MANAGER ROLE

### Step 1: Login as Manager

**Credentials:**
- Email: `ali@manager.com`
- Password: `password123`

**Actions:**
1. Open Flutter app
2. Enter manager email and password
3. Click "Login"
4. **Expected:** Redirected to Manager Dashboard

**Verify:**
- ✅ Manager Dashboard screen displayed
- ✅ Statistics cards visible
- ✅ Bottom navigation shows: Dashboard, Cars, Bookings, Profile

**Check Database:**
```sql
SELECT id, name, email, role, is_active 
FROM users 
WHERE email = 'ali@manager.com';
```
**Expected:** Role = 'manager', is_active = 1

---

### Step 2: Verify Dashboard Statistics

**Actions:**
1. View Manager Dashboard
2. **Expected:** 6 statistics cards displayed in grid
3. **Verify each card:**

   **Card 1: Customers**
   - ✅ Icon: Person icon
   - ✅ Title: "Customers"
   - ✅ Value: Number of customers (should be 6+)
   - ✅ Color: Blue

   **Card 2: Employees**
   - ✅ Icon: People icon
   - ✅ Title: "Employees"
   - ✅ Value: Number of employees (should be 4+)
   - ✅ Color: Purple

   **Card 3: Cars**
   - ✅ Icon: Car rental icon
   - ✅ Title: "Cars"
   - ✅ Value: Number of cars (should be 4+)
   - ✅ Color: Orange

   **Card 4: Total Bookings**
   - ✅ Icon: Calendar icon
   - ✅ Title: "Total Bookings"
   - ✅ Value: Total count of all bookings
   - ✅ Color: Teal

   **Card 5: Active Bookings**
   - ✅ Icon: Check circle icon
   - ✅ Title: "Active Bookings"
   - ✅ Value: Number of active bookings (should be 2+)
   - ✅ Color: Green

   **Card 6: Cancelled Bookings**
   - ✅ Icon: Cancel icon
   - ✅ Title: "Cancelled Bookings"
   - ✅ Value: Number of cancelled bookings (should be 2+)
   - ✅ Color: Red

**Compare with Database:**
```sql
SELECT 
  (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
  (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
  (SELECT COUNT(*) FROM cars) AS cars,
  (SELECT COUNT(*) FROM bookings) AS totalBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS activeBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelledBookings;
```

**Expected:** Dashboard numbers match database counts

---

### Step 3: Refresh Dashboard Statistics

**Actions:**
1. On Manager Dashboard, pull down to refresh
2. **Expected:**
   - Loading indicator appears
   - Statistics reload from API
   - Numbers update if data changed
3. **Verify:**
   - ✅ Statistics update correctly
   - ✅ Loading state handled properly
   - ✅ No errors shown

**API Endpoint:**
```
GET http://localhost:8080/api/statistics
Headers: Authorization: Bearer {token}
```

---

### Step 4: Manage Cars

**Actions:**
1. On Manager Dashboard, click "Manage Cars" button
2. **Expected:** Manage Cars Screen opens
3. **Verify:**
   - ✅ List of all cars displayed
   - ✅ Each car shows:
     - Car image (or placeholder)
     - Brand and model
     - Year
     - Daily price
     - Status badge
   - ✅ "Add Car" floating action button visible
   - ✅ Can tap on car to edit/delete
   - ✅ Search and filter options available

**Check Database:**
```sql
SELECT id, brand, model, year, daily_price, status 
FROM cars 
ORDER BY created_at DESC;
```

---

### Step 5: Add New Car

**Actions:**
1. On Manage Cars screen, click "Add Car" button (FAB)
2. **Expected:** Add Car dialog/form opens
3. Fill in car details:
   - Brand: `Honda`
   - Model: `Civic`
   - Year: `2024`
   - Type: `Sedan` (from dropdown)
   - Plate Number: `XYZ-9876`
   - Daily Price: `45.00`
   - Status: `available` (from dropdown)
   - Seats: `5`
   - Transmission: `automatic` (from dropdown)
   - Fuel Type: `gasoline` (from dropdown)
   - Image URL: `https://example.com/car.jpg` (optional)
4. Click "Save" or "Add"
5. **Expected:**
   - Loading indicator appears
   - Success message: "Car added successfully"
   - New car appears in list
6. **Verify:**
   - ✅ Car added to list
   - ✅ All details displayed correctly
   - ✅ Can see new car in list

**Check Database:**
```sql
SELECT * FROM cars WHERE plate_number = 'XYZ-9876';
```
**Expected:** Car exists with all entered details

**API Endpoint:**
```
POST http://localhost:8080/api/cars
Headers: 
  Authorization: Bearer {token}
  Content-Type: application/json
Body: {
  "brand": "Honda",
  "model": "Civic",
  "year": 2024,
  "type": "Sedan",
  "plateNumber": "XYZ-9876",
  "dailyPrice": 45.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

---

### Step 6: Edit Existing Car

**Actions:**
1. On Manage Cars screen, tap on any car
2. **Expected:** Edit Car dialog/form opens with pre-filled data
3. Modify fields (e.g., change daily price from 45.00 to 50.00)
4. Click "Save" or "Update"
5. **Expected:**
   - Loading indicator appears
   - Success message: "Car updated successfully"
   - Changes reflected in list
6. **Verify:**
   - ✅ Updated price shown in list
   - ✅ All other details unchanged
   - ✅ Success message displayed

**Check Database:**
```sql
SELECT daily_price FROM cars WHERE id = [CAR_ID];
```
**Expected:** Updated price matches what you entered

**API Endpoint:**
```
PUT http://localhost:8080/api/cars/{carId}
Headers: 
  Authorization: Bearer {token}
  Content-Type: application/json
Body: {
  "brand": "Honda",
  "model": "Civic",
  "year": 2024,
  "type": "Sedan",
  "plateNumber": "XYZ-9876",
  "dailyPrice": 50.00,  // Updated
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

---

### Step 7: Delete Car

**Actions:**
1. On Manage Cars screen, tap on a car
2. **Expected:** Edit dialog opens
3. Click "Delete" button (or trash icon)
4. Confirm deletion if prompted
5. **Expected:**
   - Loading indicator appears
   - Success message: "Car deleted successfully"
   - Car removed from list
6. **Verify:**
   - ✅ Car no longer appears in list
   - ✅ Success message shown
   - ✅ List refreshes automatically

**Check Database:**
```sql
SELECT * FROM cars WHERE id = [CAR_ID];
```
**Expected:** Car no longer exists (or is marked as deleted)

**API Endpoint:**
```
DELETE http://localhost:8080/api/cars/{carId}
Headers: Authorization: Bearer {token}
```

---

### Step 8: Manage Employees

**Actions:**
1. On Manager Dashboard, click "Manage Employees" button
2. **Expected:** Employee List Screen opens
3. **Verify:**
   - ✅ List of all employees displayed
   - ✅ Each employee shows:
     - Name
     - Email
     - Phone (if available)
     - Role badge
   - ✅ "Add Employee" floating action button visible
   - ✅ Can tap on employee to view/edit

**Check Database:**
```sql
SELECT u.id, u.name, u.email, u.phone, u.role, e.hire_date
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee'
ORDER BY u.created_at DESC;
```

---

### Step 9: Add New Employee

**Actions:**
1. On Employee List screen, click "Add Employee" button (FAB)
2. **Expected:** Add Employee Screen opens
3. Fill in employee details:
   - Name: `Sara Employee`
   - Email: `sara@employee.com`
   - Phone: `0595555555`
   - Password: `password123`
   - Hire Date: Select date (optional)
4. Click "Add Employee" or "Save"
5. **Expected:**
   - Loading indicator appears
   - Success message: "Employee added successfully"
   - New employee appears in list
6. **Verify:**
   - ✅ Employee added to list
   - ✅ Can see employee details
   - ✅ Employee can login with provided credentials

**Check Database:**
```sql
SELECT u.id, u.name, u.email, u.role, e.hire_date
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.email = 'sara@employee.com';
```
**Expected:** Employee exists with role = 'employee'

**Note:** Employee creation may use the same registration endpoint or a separate employee creation endpoint

---

### Step 10: View All Bookings (Manager View)

**Actions:**
1. On Manager Dashboard, click "View All Bookings" button (if available)
2. OR Navigate to "Bookings" tab in bottom navigation
3. **Expected:** Bookings list screen opens
4. **Verify:**
   - ✅ Shows ALL bookings (not filtered by employee)
   - ✅ Can see:
     - Customer name
     - Car details
     - Assigned employee (if any)
     - Status
     - Dates
   - ✅ Can filter by status
   - ✅ Can tap on booking to see details

**Check Database:**
```sql
SELECT 
    b.id,
    u.name AS customer,
    c.brand,
    c.model,
    b.status,
    e.user_id AS assigned_employee_id
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
LEFT JOIN employees e ON b.assigned_employee_id = e.user_id
ORDER BY b.created_at DESC;
```

**Expected:** All bookings visible to manager

---

### Step 11: View Booking Details (Manager)

**Actions:**
1. From bookings list, tap on any booking
2. **Expected:** Booking Details Screen opens
3. **Verify:**
   - ✅ Full booking information:
     - Booking ID
     - Customer details (name, email, phone)
     - Car details (full information)
     - Pickup/return locations and dates
     - Total price
     - Status
     - Assigned employee (if any)
   - ✅ Can update booking status
   - ✅ Can assign employee to booking (if not assigned)

---

### Step 12: Update Booking Status (Manager)

**Actions:**
1. From Booking Details, click "Update Status" button
2. Select new status from dropdown
3. Click "Update"
4. **Expected:**
   - Status updated
   - Success message shown
   - UI reflects new status
5. **Verify:**
   - ✅ Status badge updates
   - ✅ Status in list view updates
   - ✅ Database updated

**Check Database:**
```sql
SELECT status FROM bookings WHERE id = [BOOKING_ID];
```

---

### Step 13: Assign Employee to Booking

**Actions:**
1. From Booking Details, if no employee assigned
2. Click "Assign Employee" or similar button
3. Select employee from list
4. Click "Assign"
5. **Expected:**
   - Employee assigned to booking
   - Success message shown
   - Employee name appears in booking details
6. **Verify:**
   - ✅ Employee assigned in database
   - ✅ Employee can see booking in their assigned bookings list

**Check Database:**
```sql
SELECT assigned_employee_id 
FROM bookings 
WHERE id = [BOOKING_ID];
```
**Expected:** assigned_employee_id matches selected employee's user_id

---

### Step 14: Browse Cars (Manager View)

**Actions:**
1. Navigate to "Cars" tab
2. **Expected:** Cars List Screen opens
3. **Verify:**
   - ✅ All cars displayed
   - ✅ Can search and filter
   - ✅ Can view car details
   - ✅ Same functionality as customer view
   - ✅ Can navigate to Manage Cars from here (if button available)

---

### Step 15: View Profile (Manager)

**Actions:**
1. Navigate to "Profile" tab
2. **Expected:** Profile Screen opens
3. **Verify:**
   - ✅ Manager name displayed
   - ✅ Email displayed
   - ✅ Phone displayed (if available)
   - ✅ Role shows "Manager" (capitalized)
   - ✅ Avatar letter based on name
   - ✅ Edit button visible
   - ✅ Logout button visible

---

### Step 16: Edit Profile (Manager)

**Actions:**
1. From Profile screen, click "Edit" button
2. Update name or phone
3. Click "Save"
4. **Expected:**
   - Profile updated
   - Success message shown
   - Changes reflected in UI
5. **Verify:**
   - ✅ Updated information displayed
   - ✅ Database updated

**Check Database:**
```sql
SELECT name, phone FROM users WHERE email = 'ali@manager.com';
```

---

### Step 17: Logout (Manager)

**Actions:**
1. From Profile screen, click "Logout"
2. Confirm if prompted
3. **Expected:** Redirected to Login Screen
4. **Verify:**
   - ✅ Login form displayed
   - ✅ Session cleared
   - ✅ Can login again

---

## Database Verification Queries

### Check Employee Bookings
```sql
-- Get all bookings assigned to a specific employee
SELECT 
    b.id,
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
```

### Check Manager Statistics
```sql
-- Verify dashboard statistics
SELECT 
  (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
  (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
  (SELECT COUNT(*) FROM cars) AS cars,
  (SELECT COUNT(*) FROM bookings) AS totalBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS activeBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelledBookings;
```

### Check All Employees
```sql
-- List all employees with their details
SELECT 
    u.id,
    u.name,
    u.email,
    u.phone,
    u.role,
    e.hire_date,
    u.is_active
FROM users u
LEFT JOIN employees e ON u.id = e.user_id
WHERE u.role = 'employee'
ORDER BY u.created_at DESC;
```

### Check All Cars
```sql
-- List all cars with details
SELECT 
    id,
    brand,
    model,
    year,
    type,
    plate_number,
    daily_price,
    status,
    seats,
    transmission,
    fuel_type
FROM cars
ORDER BY created_at DESC;
```

### Check Booking Status Updates
```sql
-- Track booking status changes
SELECT 
    id,
    status,
    customer_id,
    assigned_employee_id,
    created_at
FROM bookings
ORDER BY created_at DESC
LIMIT 10;
```

---

## Expected Results Summary

### Employee Role:
- ✅ Can view assigned bookings only
- ✅ Can check in/check out bookings
- ✅ Can update booking status
- ✅ Can browse cars (view only)
- ✅ Can view and edit own profile
- ✅ Cannot manage cars
- ✅ Cannot manage employees
- ✅ Cannot see all bookings (only assigned)

### Manager Role:
- ✅ Can view dashboard with real-time statistics
- ✅ Can manage cars (add, edit, delete)
- ✅ Can manage employees (view, add, edit)
- ✅ Can view all bookings
- ✅ Can update booking status
- ✅ Can assign employees to bookings
- ✅ Can view and edit own profile
- ✅ Full system access

---

## Quick Test Checklist

### Employee:
- [ ] Login successful
- [ ] Assigned bookings displayed
- [ ] Booking details show correctly
- [ ] Check in works
- [ ] Check out works
- [ ] Status update works
- [ ] Profile displays correctly
- [ ] Profile edit works
- [ ] Logout works

### Manager:
- [ ] Login successful
- [ ] Dashboard statistics display correctly
- [ ] Statistics match database
- [ ] Manage Cars screen accessible
- [ ] Add car works
- [ ] Edit car works
- [ ] Delete car works
- [ ] Manage Employees screen accessible
- [ ] Add employee works
- [ ] View all bookings works
- [ ] Update booking status works
- [ ] Profile displays correctly
- [ ] Logout works

---

## Troubleshooting

### If Employee Sees No Bookings:
1. **Check if bookings are assigned:**
   ```sql
   SELECT COUNT(*) FROM bookings WHERE assigned_employee_id = [EMPLOYEE_USER_ID];
   ```
2. **Assign booking to employee:**
   ```sql
   UPDATE bookings 
   SET assigned_employee_id = [EMPLOYEE_USER_ID] 
   WHERE id = [BOOKING_ID];
   ```

### If Manager Dashboard Shows Zeros:
1. **Check database has data:**
   ```sql
   SELECT COUNT(*) FROM users WHERE role = 'customer';
   SELECT COUNT(*) FROM users WHERE role = 'employee';
   SELECT COUNT(*) FROM cars;
   SELECT COUNT(*) FROM bookings;
   ```
2. **Verify statistics API:**
   ```
   GET http://localhost:8080/api/statistics
   Headers: Authorization: Bearer {token}
   ```

### If Car Add/Edit Fails:
1. **Check authorization token**
2. **Verify all required fields provided**
3. **Check backend logs for errors**
4. **Verify plate number is unique**

---

## API Endpoints Reference

### Employee Endpoints:
- `GET /api/bookings?employeeId={id}` - Get assigned bookings
- `PATCH /api/bookings/{id}/status` - Update booking status

### Manager Endpoints:
- `GET /api/statistics` - Get dashboard statistics
- `GET /api/cars` - Get all cars
- `POST /api/cars` - Add new car
- `PUT /api/cars/{id}` - Update car
- `DELETE /api/cars/{id}` - Delete car
- `GET /api/users/employees` - Get all employees
- `GET /api/bookings` - Get all bookings
- `PATCH /api/bookings/{id}/status` - Update booking status

---

## Summary

This comprehensive testing scenario covers:
- ✅ Employee login and navigation
- ✅ Employee booking management (view, check in, check out, update status)
- ✅ Manager login and dashboard
- ✅ Manager car management (add, edit, delete)
- ✅ Manager employee management (view, add)
- ✅ Manager booking oversight
- ✅ Profile management for both roles
- ✅ Database verification queries

**Follow these scenarios step-by-step to verify all functionality works correctly!** 🎉
