# Complete Testing Scenario - Car Rental App

This guide will help you test **ALL features** of the car rental application to ensure everything works 100%.

---

## Prerequisites

### 1. Database Setup
- ✅ Run `database_setup.sql` in MySQL Workbench
- ✅ Run `sample_data.sql` in MySQL Workbench
- ✅ Run `ADD_ACTIVE_BOOKINGS_FINAL.sql` (or similar) to add active bookings

### 2. Backend Running
```bash
cd car-rental-backend
mvn spring-boot:run
```
**Wait for:** `Started CarRentalApplication` message

### 3. Flutter App Running
```bash
cd flutter_application_1
flutter run
```

### 4. Verify Data Exists
Run this in MySQL Workbench:
```sql
USE car_rental_db;
SELECT 'Manager' AS Role, COUNT(*) AS Count FROM users WHERE role = 'manager'
UNION ALL
SELECT 'Employees', COUNT(*) FROM users WHERE role = 'employee'
UNION ALL
SELECT 'Customers', COUNT(*) FROM users WHERE role = 'customer'
UNION ALL
SELECT 'Cars', COUNT(*) FROM cars
UNION ALL
SELECT 'Bookings', COUNT(*) FROM bookings;
```

**Expected:**
- Manager: 1
- Employees: 4+
- Customers: 6+
- Cars: 4+
- Bookings: 4+ (including 2 active, 2 cancelled)

---

## Test Scenario 1: CUSTOMER

### Step 1: Login as Customer

**Credentials:**
- Email: `ahmed@customer.com`
- Password: `password123`

**OR use any customer email from your database:**
```sql
SELECT email, name FROM users WHERE role = 'customer' LIMIT 1;
```

**Actions:**
1. Open Flutter app
2. Enter email and password
3. Click "Login"
4. **Expected:** Redirected to Home Screen

**Verify:**
- ✅ Bottom navigation bar visible
- ✅ Can see tabs: Home, Cars, Favorites, Bookings, Profile

---

### Step 2: Browse Cars

**Actions:**
1. Click on "Cars" tab (or navigate to Cars List)
2. **Expected:** List of available cars displayed
3. Scroll through the list
4. **Verify:**
   - ✅ Car images/brand names visible
   - ✅ Car details (model, price, type) shown
   - ✅ Can scroll through multiple cars

---

### Step 3: View Car Details

**Actions:**
1. Tap on any car from the list
2. **Expected:** Car Details Screen opens
3. **Verify:**
   - ✅ Car information displayed (brand, model, year, price)
   - ✅ Car specifications shown (seats, transmission, fuel type)
   - ✅ "Book Now" or "Add to Favorites" button visible

---

### Step 4: Make a Booking

**Actions:**
1. From Car Details, click "Book Now" (or navigate to Booking Screen)
2. Select pickup date (future date)
3. Select return date (after pickup date)
4. Select pickup location
5. Select dropoff location
6. Review total price
7. Click "Confirm Booking" or "Proceed to Payment"
8. **Expected:** Booking created successfully

**Verify:**
- ✅ Success message shown
- ✅ Redirected to "My Bookings" or confirmation screen
- ✅ Booking appears in bookings list

**Check Database:**
```sql
SELECT b.id, u.name AS customer, c.brand, c.model, b.status, b.total_price
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
WHERE u.email = 'ahmed@customer.com'
ORDER BY b.created_at DESC
LIMIT 1;
```

---

### Step 5: View My Bookings

**Actions:**
1. Navigate to "Bookings" tab
2. **Expected:** List of customer's bookings displayed
3. **Verify:**
   - ✅ All bookings for this customer shown
   - ✅ Booking status visible (pending, confirmed, active, completed, cancelled)
   - ✅ Booking details visible (car, dates, price)
   - ✅ Can tap on booking to see details

---

### Step 6: View Booking Details

**Actions:**
1. Tap on any booking from the list
2. **Expected:** Booking Details Screen opens
3. **Verify:**
   - ✅ Full booking information displayed
   - ✅ Car details shown
   - ✅ Pickup/return dates and locations shown
   - ✅ Total price displayed
   - ✅ Status badge visible
   - ✅ "Cancel Booking" button visible (if booking is not completed/cancelled)

---

### Step 7: Cancel a Booking (Optional)

**Actions:**
1. From Booking Details, click "Cancel Booking"
2. Confirm cancellation
3. **Expected:** Booking status changes to "cancelled"
4. **Verify:**
   - ✅ Success message shown
   - ✅ Booking status updated in list
   - ✅ Booking marked as cancelled

**Check Database:**
```sql
SELECT status FROM bookings WHERE customer_id = (SELECT id FROM users WHERE email = 'ahmed@customer.com') ORDER BY created_at DESC LIMIT 1;
```
**Expected:** `cancelled`

---

### Step 8: View Profile

**Actions:**
1. Navigate to "Profile" tab
2. **Expected:** Profile Screen opens
3. **Verify:**
   - ✅ Customer name displayed
   - ✅ Email displayed
   - ✅ Phone number displayed
   - ✅ "Edit Profile" button visible
   - ✅ "Logout" button visible

---

### Step 9: Logout

**Actions:**
1. Click "Logout" button
2. **Expected:** Redirected to Login Screen
3. **Verify:**
   - ✅ Login form displayed
   - ✅ No user data in session

---

## Test Scenario 2: EMPLOYEE

### Step 1: Login as Employee

**Credentials:**
- Email: `mohammed@employee.com` (or any employee email)
- Password: `password123`

**Get employee email:**
```sql
SELECT email, name FROM users WHERE role = 'employee' LIMIT 1;
```

**Actions:**
1. Open Flutter app
2. Enter employee email and password
3. Click "Login"
4. **Expected:** Redirected to Employee Dashboard/Home

**Verify:**
- ✅ Employee-specific navigation visible
- ✅ Can see "My Bookings" or "Assigned Bookings" option

---

### Step 2: View Assigned Bookings

**Actions:**
1. Navigate to "My Bookings" or "Assigned Bookings"
2. **Expected:** List of bookings assigned to this employee
3. **Verify:**
   - ✅ Only bookings assigned to logged-in employee shown
   - ✅ Booking details visible (customer name, car, dates)
   - ✅ Booking status visible
   - ✅ Can tap on booking to see details

**Check Database:**
```sql
SELECT b.id, u.name AS customer, c.brand, c.model, b.status
FROM bookings b
JOIN users u ON b.customer_id = u.id
JOIN cars c ON b.car_id = c.id
WHERE b.assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
```

---

### Step 3: View Booking Details

**Actions:**
1. Tap on any assigned booking
2. **Expected:** Booking Details Screen opens
3. **Verify:**
   - ✅ Full booking information displayed
   - ✅ Customer details shown
   - ✅ Car details shown
   - ✅ Pickup/return dates and locations shown
   - ✅ Status visible
   - ✅ Action buttons visible (Check In, Check Out, Update Status)

---

### Step 4: Check In (if booking is confirmed/pending)

**Actions:**
1. From Booking Details, if booking status is "confirmed" or "pending"
2. Click "Check In" button
3. **Expected:** Booking status changes to "active"
4. **Verify:**
   - ✅ Success message shown
   - ✅ Status updated in booking list
   - ✅ Booking marked as "active"

**Check Database:**
```sql
SELECT status FROM bookings WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com') AND status = 'active';
```

---

### Step 5: Check Out (if booking is active)

**Actions:**
1. From Booking Details, if booking status is "active"
2. Click "Check Out" button
3. **Expected:** Booking status changes to "completed"
4. **Verify:**
   - ✅ Success message shown
   - ✅ Status updated in booking list
   - ✅ Booking marked as "completed"

---

### Step 6: Update Booking Status

**Actions:**
1. From Booking Details, click "Update Status"
2. Select new status from dropdown
3. Click "Update"
4. **Expected:** Booking status updated
5. **Verify:**
   - ✅ Success message shown
   - ✅ Status updated in list
   - ✅ New status reflected in UI

---

### Step 7: View Profile & Logout

**Actions:**
1. Navigate to Profile
2. **Verify:** Employee information displayed
3. Click "Logout"
4. **Expected:** Redirected to Login Screen

---

## Test Scenario 3: MANAGER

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
- ✅ Dashboard with statistics cards visible
- ✅ Statistics show real numbers (not 0)

---

### Step 2: Verify Dashboard Statistics

**Actions:**
1. View Manager Dashboard
2. **Expected:** Statistics cards displayed
3. **Verify each card:**
   - ✅ **Customers:** Shows number of customers (should be 6+)
   - ✅ **Employees:** Shows number of employees (should be 4+)
   - ✅ **Cars:** Shows number of cars (should be 4+)
   - ✅ **Total Bookings:** Shows total bookings count
   - ✅ **Active Bookings:** Shows active bookings (should be 2)
   - ✅ **Cancelled Bookings:** Shows cancelled bookings (should be 2)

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

**Expected:** Numbers match dashboard

---

### Step 3: Pull to Refresh Statistics

**Actions:**
1. On Manager Dashboard, pull down to refresh
2. **Expected:** Statistics reload
3. **Verify:**
   - ✅ Loading indicator appears
   - ✅ Statistics update
   - ✅ Numbers remain accurate

---

### Step 4: Manage Cars

**Actions:**
1. Click "Manage Cars" button on dashboard
2. **Expected:** Manage Cars Screen opens
3. **Verify:**
   - ✅ List of all cars displayed
   - ✅ Car details visible (brand, model, price, status)
   - ✅ "Add Car" button visible
   - ✅ Can tap on car to edit/delete

---

### Step 5: Add New Car

**Actions:**
1. Click "Add Car" button
2. Fill in car details:
   - Brand: `Toyota`
   - Model: `Corolla`
   - Year: `2024`
   - Type: `Sedan`
   - Plate Number: `TEST-1234`
   - Daily Price: `45.00`
   - Status: `available`
   - Seats: `5`
   - Transmission: `automatic`
   - Fuel Type: `gasoline`
3. Click "Save" or "Add"
4. **Expected:** Car added successfully

**Verify:**
- ✅ Success message shown
- ✅ Car appears in cars list
- ✅ Car count in dashboard increases by 1

**Check Database:**
```sql
SELECT * FROM cars WHERE plate_number = 'TEST-1234';
```

---

### Step 6: Edit Car

**Actions:**
1. From Manage Cars, tap on any car
2. Click "Edit" button
3. Change price (e.g., from 45.00 to 50.00)
4. Click "Save"
5. **Expected:** Car updated successfully

**Verify:**
- ✅ Success message shown
- ✅ Updated price reflected in list
- ✅ Changes saved in database

---

### Step 7: Delete Car (Optional)

**Actions:**
1. From Manage Cars, tap on a car
2. Click "Delete" button
3. Confirm deletion
4. **Expected:** Car deleted successfully

**Verify:**
- ✅ Success message shown
- ✅ Car removed from list
- ✅ Car count in dashboard decreases by 1

---

### Step 8: Manage Employees

**Actions:**
1. From Manager Dashboard, click "Manage Employees"
2. **Expected:** Employee List Screen opens
3. **Verify:**
   - ✅ List of all employees displayed
   - ✅ Employee details visible (name, email, job title)
   - ✅ "Add Employee" button visible
   - ✅ Can tap on employee to edit

---

### Step 9: View Employee Details

**Actions:**
1. Tap on any employee from the list
2. **Expected:** Employee Details or Edit Screen opens
3. **Verify:**
   - ✅ Employee information displayed
   - ✅ Can edit name, email
   - ✅ Job title visible

---

### Step 10: Add New Employee

**Actions:**
1. Click "Add Employee" button
2. Fill in employee details:
   - Name: `Test Employee`
   - Email: `test@employee.com`
   - Phone: `0591234567`
   - Password: `password123`
   - Role: `employee`
3. Click "Save"
4. **Expected:** Employee created successfully

**Verify:**
- ✅ Success message shown
- ✅ Employee appears in list
- ✅ Employee count in dashboard increases by 1

**Check Database:**
```sql
SELECT * FROM users WHERE email = 'test@employee.com';
SELECT * FROM employees WHERE user_id = (SELECT id FROM users WHERE email = 'test@employee.com');
```

---

### Step 11: View Employee Bookings

**Actions:**
1. From Manager Dashboard, click "Employee Bookings"
2. **Expected:** Employee Bookings Screen opens
3. **Verify:**
   - ✅ List of all bookings displayed
   - ✅ Bookings show assigned employee
   - ✅ Can filter by employee or status
   - ✅ Can tap on booking to see details

---

### Step 12: View Profile & Logout

**Actions:**
1. Navigate to Profile
2. **Verify:** Manager information displayed
3. Click "Logout"
4. **Expected:** Redirected to Login Screen

---

## Final Verification Checklist

### Database Verification

Run these queries to verify all data:

```sql
USE car_rental_db;

-- Check all users
SELECT role, COUNT(*) AS count FROM users GROUP BY role;

-- Check bookings by status
SELECT status, COUNT(*) AS count FROM bookings GROUP BY status;

-- Check cars
SELECT status, COUNT(*) AS count FROM cars GROUP BY status;

-- Check employees linked to users
SELECT COUNT(*) AS employee_count FROM employees;

-- Check wallets
SELECT COUNT(*) AS wallet_count FROM wallets;
```

### Backend API Verification

Test these endpoints in Postman (with manager token):

1. **GET /api/statistics**
   - Should return counts for customers, employees, cars, bookings

2. **GET /api/cars**
   - Should return list of all cars

3. **GET /api/users/employees**
   - Should return list of all employees

4. **GET /api/bookings**
   - Should return list of bookings

### Flutter App Verification

**All Screens Should:**
- ✅ Load without errors
- ✅ Display data correctly
- ✅ Handle loading states
- ✅ Show error messages when needed
- ✅ Navigate correctly between screens
- ✅ Save/update data successfully

---

## Common Issues & Solutions

### Issue 1: Statistics Show 0
**Solution:**
- Check if backend is running
- Verify data exists in database
- Check if logged in as manager
- Restart backend

### Issue 2: Cannot Login
**Solution:**
- Verify user exists in database
- Check email/password spelling
- Ensure backend is running
- Check backend logs for errors

### Issue 3: Bookings Not Showing
**Solution:**
- Verify bookings exist in database
- Check if employee is assigned to bookings
- Verify booking status
- Check API response in backend logs

### Issue 4: Cannot Add Car/Employee
**Solution:**
- Verify logged in as manager
- Check token is valid
- Verify backend endpoint is accessible
- Check backend logs for errors

---

## Success Criteria

Your project is working 100% if:

✅ **Customer can:**
- Login successfully
- Browse and view cars
- Make bookings
- View their bookings
- Cancel bookings
- View and edit profile
- Logout

✅ **Employee can:**
- Login successfully
- View assigned bookings
- Check in/out bookings
- Update booking status
- View profile
- Logout

✅ **Manager can:**
- Login successfully
- View dashboard with real statistics
- Manage cars (add, edit, delete)
- Manage employees (view, add, edit)
- View all employee bookings
- View profile
- Logout

✅ **All data:**
- Persists in database
- Updates in real-time
- Displays correctly in UI
- Statistics are accurate

---

## Test Completion

After completing all scenarios:

1. ✅ All three roles can login
2. ✅ All features work as expected
3. ✅ Data persists correctly
4. ✅ Statistics show real numbers
5. ✅ No errors in console/logs
6. ✅ UI displays correctly
7. ✅ Navigation works smoothly

**Your project is 100% functional!** 🎉

---

## Next Steps (Optional Enhancements)

- Add search/filter functionality
- Add notifications
- Add payment integration
- Add car images
- Add booking history
- Add reports/analytics
