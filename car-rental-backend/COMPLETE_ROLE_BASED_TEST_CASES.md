# Complete Role-Based Test Cases - Car Rental App

## Overview

This document provides comprehensive test cases to verify strict role-based access control (RBAC) for Customer, Employee, and Manager roles. Each test case includes preconditions, steps, expected results, and validation checks.

---

## 📋 TEST ENVIRONMENT SETUP

### Prerequisites
- Backend running on `http://localhost:8080`
- Database populated with test data
- Test users created:
  - Customer: `ahmed@customer.com` / `password123`
  - Employee: `mohammed@employee.com` / `password123`
  - Manager: `ali@manager.com` / `password123`

### Test Data Requirements
- At least 3 cars in database
- At least 2 bookings (one assigned to employee, one unassigned)
- At least 2 employees in database
- At least 2 customers in database

---

## 👤 CUSTOMER ROLE TEST CASES

### Preconditions
- User with role `customer` exists
- User is logged in as customer
- JWT token is valid

---

### ✅ CUSTOMER POSITIVE TEST CASES

#### TC-C-001: View Available Cars
**Objective:** Verify customer can view all available cars

**Preconditions:**
- Logged in as customer
- At least 1 car exists in database

**Test Steps:**
1. Navigate to Cars List screen
2. Observe car cards displayed

**Expected Results:**
- ✅ Cars list displays all available cars
- ✅ Each car shows: name, type, price, image
- ✅ Can scroll through list
- ✅ Can tap car to view details

**Backend Validation:**
```sql
-- Verify cars are available
SELECT COUNT(*) FROM cars WHERE status = 'available';
```
**API Check:**
```
GET /api/cars
Headers: Authorization: Bearer {customer_token}
Expected: 200 OK, returns list of cars
```

**UI Checks:**
- ✅ Car cards render correctly
- ✅ Car details accessible
- ✅ No errors in console

---

#### TC-C-002: Favorite Icon Visibility
**Objective:** Verify customer can see and use favorite heart icon

**Preconditions:**
- Logged in as customer
- On Cars List screen

**Test Steps:**
1. Observe car cards
2. Check for heart icon on each car card
3. Tap heart icon on a car
4. Navigate to Car Details
5. Check for heart icon in AppBar

**Expected Results:**
- ✅ Heart icon visible on car cards (outline or filled)
- ✅ Heart icon visible in Car Details AppBar
- ✅ Can tap to toggle favorite
- ✅ Icon changes color when favorited (red when favorite, gray when not)

**Backend Validation:**
```sql
-- After favoriting, check database
SELECT * FROM favorites WHERE user_id = {customer_user_id} AND car_id = {car_id};
```
**API Check:**
```
POST /api/favorites/{carId}
Headers: Authorization: Bearer {customer_token}
Expected: 201 Created
```

**UI Checks:**
- ✅ Heart icon visible (not hidden)
- ✅ Icon state updates after toggle
- ✅ Success message shown

---

#### TC-C-003: Add Car to Favorites
**Objective:** Verify customer can add car to favorites

**Preconditions:**
- Logged in as customer
- Car exists and is not favorited

**Test Steps:**
1. Navigate to Cars List
2. Tap heart icon (outline) on a car
3. Observe icon change
4. Navigate to Favorites screen
5. Verify car appears in favorites

**Expected Results:**
- ✅ Heart icon changes from outline to filled (red)
- ✅ Success message: "Added to favorites"
- ✅ Car appears in Favorites screen
- ✅ Favorite persists after app restart

**Backend Validation:**
```sql
-- Verify favorite was created
SELECT * FROM favorites 
WHERE user_id = {customer_user_id} AND car_id = {car_id};
Expected: 1 row returned
```
**API Check:**
```
POST /api/favorites/{carId}
Headers: Authorization: Bearer {customer_token}
Expected: 201 Created, {"message": "Car added to favorites"}
```

**UI Checks:**
- ✅ Icon updates immediately
- ✅ No loading spinner stuck
- ✅ Favorites screen shows the car

---

#### TC-C-004: Remove Car from Favorites
**Objective:** Verify customer can remove car from favorites

**Preconditions:**
- Logged in as customer
- Car is already favorited

**Test Steps:**
1. Navigate to Favorites screen
2. Tap heart icon on a favorite car
3. Observe car removal
4. Navigate back to Cars List
5. Verify heart icon is outline

**Expected Results:**
- ✅ Car removed from Favorites screen
- ✅ Success message: "Removed from favorites"
- ✅ Heart icon on car card changes to outline
- ✅ Favorite removed from database

**Backend Validation:**
```sql
-- Verify favorite was deleted
SELECT * FROM favorites 
WHERE user_id = {customer_user_id} AND car_id = {car_id};
Expected: 0 rows returned
```
**API Check:**
```
DELETE /api/favorites/{carId}
Headers: Authorization: Bearer {customer_token}
Expected: 200 OK, {"message": "Car removed from favorites"}
```

**UI Checks:**
- ✅ Car disappears from list immediately
- ✅ No errors shown
- ✅ Icon state updates

---

#### TC-C-005: Create Booking
**Objective:** Verify customer can create a booking

**Preconditions:**
- Logged in as customer
- Car exists and is available
- Customer has sufficient wallet balance (if using wallet)

**Test Steps:**
1. Navigate to Car Details
2. Tap "Book Now" button
3. Fill booking form:
   - Pickup date/time
   - Return date/time
   - Pickup location
   - Dropoff location
4. Submit booking
5. Navigate to My Bookings

**Expected Results:**
- ✅ Booking form displays correctly
- ✅ Booking created successfully
- ✅ Success message shown
- ✅ Booking appears in "My Bookings" screen
- ✅ Booking status = "pending"

**Backend Validation:**
```sql
-- Verify booking was created
SELECT * FROM bookings 
WHERE customer_id = {customer_user_id} 
ORDER BY created_at DESC LIMIT 1;
Expected: 1 row, status = 'pending', assigned_employee_id = NULL
```
**API Check:**
```
POST /api/bookings
Headers: Authorization: Bearer {customer_token}
Body: {carId, pickupDatetime, returnDatetime, ...}
Expected: 201 Created
```

**UI Checks:**
- ✅ Booking appears in My Bookings
- ✅ Booking details correct
- ✅ Status badge shows "Pending"

---

#### TC-C-006: View My Bookings (Own Bookings Only)
**Objective:** Verify customer can only see their own bookings

**Preconditions:**
- Logged in as customer (e.g., `ahmed@customer.com`)
- Customer has created at least 1 booking
- Another customer has created bookings

**Test Steps:**
1. Navigate to "My Bookings" tab
2. Observe bookings list
3. Verify booking details

**Expected Results:**
- ✅ Only customer's own bookings displayed
- ✅ No bookings from other customers visible
- ✅ Booking details correct (car, dates, price)
- ✅ Can tap booking to view details

**Backend Validation:**
```sql
-- Verify only customer's bookings returned
SELECT COUNT(*) FROM bookings WHERE customer_id = {customer_user_id};
-- Compare with API response count
```
**API Check:**
```
GET /api/bookings?customerId={customer_user_id}
Headers: Authorization: Bearer {customer_token}
Expected: 200 OK, returns only customer's bookings
```

**UI Checks:**
- ✅ "My Bookings" tab visible
- ✅ Only own bookings shown
- ✅ No other customers' bookings visible

---

#### TC-C-007: View Booking Details
**Objective:** Verify customer can view their booking details

**Preconditions:**
- Logged in as customer
- Customer has at least 1 booking

**Test Steps:**
1. Navigate to My Bookings
2. Tap on a booking card
3. Observe booking details screen

**Expected Results:**
- ✅ Booking details screen opens
- ✅ Shows: car details, dates, locations, price, status
- ✅ All information correct
- ✅ Can navigate back

**Backend Validation:**
```sql
-- Verify booking belongs to customer
SELECT * FROM bookings 
WHERE id = {booking_id} AND customer_id = {customer_user_id};
Expected: 1 row returned
```
**API Check:**
```
GET /api/bookings/{bookingId}
Headers: Authorization: Bearer {customer_token}
Expected: 200 OK, returns booking details
```

**UI Checks:**
- ✅ All fields populated correctly
- ✅ No "N/A" or null values
- ✅ Status badge displays correctly

---

#### TC-C-008: Update Profile (Name, Email, Phone)
**Objective:** Verify customer can update their profile

**Preconditions:**
- Logged in as customer
- Profile screen accessible

**Test Steps:**
1. Navigate to Profile screen
2. Observe current profile data
3. Edit name field
4. Edit email field
5. Edit phone field
6. Tap "Save" button

**Expected Results:**
- ✅ Profile data loads correctly
- ✅ Can edit name, email, phone
- ✅ Success message shown
- ✅ Changes saved to database
- ✅ Updated data displayed

**Backend Validation:**
```sql
-- Verify profile updated
SELECT name, email, phone FROM users WHERE id = {customer_user_id};
Expected: Updated values match input
```
**API Check:**
```
PUT /api/users/me
Headers: Authorization: Bearer {customer_token}
Body: {name, email, phone}
Expected: 200 OK, returns updated user
```

**UI Checks:**
- ✅ Form fields editable
- ✅ Save button works
- ✅ Success message shown
- ✅ Updated data reflects immediately

---

### ❌ CUSTOMER NEGATIVE TEST CASES

#### TC-C-N-001: Cannot See Employee Bookings
**Objective:** Verify customer cannot access employee bookings

**Preconditions:**
- Logged in as customer
- Employee bookings exist in database

**Test Steps:**
1. Try to navigate to "Employee Bookings" (if accessible)
2. Try direct API call: `GET /api/bookings/employee`
3. Check if employee bookings visible anywhere

**Expected Results:**
- ❌ "Employee Bookings" tab/screen NOT visible
- ❌ If accessed directly, shows error or redirects
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Verify customer cannot query employee bookings
-- This should be blocked at API level
```
**API Check:**
```
GET /api/bookings/employee
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden, {"error": "Access denied..."}
```

**UI Checks:**
- ❌ No "Employee Bookings" in navigation
- ❌ Cannot access employee bookings screen

---

#### TC-C-N-002: Cannot See Other Customers' Bookings
**Objective:** Verify customer cannot see other customers' bookings

**Preconditions:**
- Logged in as customer A (`ahmed@customer.com`)
- Customer B has bookings
- Customer A tries to access Customer B's bookings

**Test Steps:**
1. Note Customer A's user ID
2. Try API call with Customer B's ID: `GET /api/bookings?customerId={customer_b_id}`
3. Check My Bookings screen

**Expected Results:**
- ❌ API returns 403 or only Customer A's bookings
- ❌ My Bookings shows only Customer A's bookings
- ❌ No access to Customer B's bookings

**Backend Validation:**
```sql
-- Verify API filters by logged-in user
-- Customer A should only see their bookings
SELECT COUNT(*) FROM bookings WHERE customer_id = {customer_a_id};
-- Compare with API response
```
**API Check:**
```
GET /api/bookings?customerId={customer_b_id}
Headers: Authorization: Bearer {customer_a_token}
Expected: 403 Forbidden OR only returns customer_a bookings
```

**UI Checks:**
- ❌ My Bookings shows only own bookings
- ❌ No other customers' bookings visible

---

#### TC-C-N-003: Cannot Access Manager Dashboard
**Objective:** Verify customer cannot access manager features

**Preconditions:**
- Logged in as customer

**Test Steps:**
1. Check bottom navigation
2. Try to access manager dashboard (if URL known)
3. Try API: `GET /api/statistics`

**Expected Results:**
- ❌ Manager Dashboard NOT in navigation
- ❌ Cannot access manager screens
- ❌ Statistics API may return 403 or empty data

**Backend Validation:**
```sql
-- Manager-only endpoints should reject customer
```
**API Check:**
```
GET /api/statistics
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden OR empty data (depending on implementation)
```

**UI Checks:**
- ❌ No manager navigation items
- ❌ Cannot access manager screens

---

#### TC-C-N-004: Cannot Manage Employees
**Objective:** Verify customer cannot access employee management

**Preconditions:**
- Logged in as customer

**Test Steps:**
1. Try API: `GET /api/users/employees`
2. Try API: `POST /api/users/employees`
3. Check UI for employee management

**Expected Results:**
- ❌ Employee management NOT visible in UI
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Customer should not access employee endpoints
```
**API Check:**
```
GET /api/users/employees
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden (if secured) OR empty list
```

**UI Checks:**
- ❌ No "Manage Employees" button/screen
- ❌ Cannot access employee list

---

#### TC-C-N-005: Cannot Assign Bookings
**Objective:** Verify customer cannot assign bookings to employees

**Preconditions:**
- Logged in as customer
- Customer has a booking

**Test Steps:**
1. Open booking details
2. Check for "Assign Employee" button
3. Try API: `PATCH /api/bookings/{id}/assign`

**Expected Results:**
- ❌ No "Assign Employee" button visible
- ❌ Cannot assign bookings
- ❌ API returns 403 if called directly

**Backend Validation:**
```sql
-- Customer should not be able to modify assigned_employee_id
```
**API Check:**
```
PATCH /api/bookings/{id}/assign
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden
```

**UI Checks:**
- ❌ No assignment UI elements
- ❌ Cannot modify booking assignment

---

#### TC-C-N-006: Cannot Update Booking Status
**Objective:** Verify customer cannot change booking status

**Preconditions:**
- Logged in as customer
- Customer has a booking with status "pending"

**Test Steps:**
1. Open booking details
2. Check for status update buttons
3. Try API: `PATCH /api/bookings/{id}/status`

**Expected Results:**
- ❌ No status update buttons visible
- ❌ Cannot change booking status
- ❌ API returns 403 if called directly

**Backend Validation:**
```sql
-- Customer should not modify booking status
SELECT status FROM bookings WHERE id = {booking_id};
-- Status should remain unchanged
```
**API Check:**
```
PATCH /api/bookings/{id}/status
Headers: Authorization: Bearer {customer_token}
Body: {"status": "confirmed"}
Expected: 403 Forbidden
```

**UI Checks:**
- ❌ No status update UI
- ❌ Status is read-only for customers

---

## 👔 EMPLOYEE ROLE TEST CASES

### Preconditions
- User with role `employee` exists
- User is logged in as employee
- JWT token is valid
- At least 1 booking assigned to this employee

---

### ✅ EMPLOYEE POSITIVE TEST CASES

#### TC-E-001: View Assigned Bookings Only
**Objective:** Verify employee can see only their assigned bookings

**Preconditions:**
- Logged in as employee (`mohammed@employee.com`)
- At least 1 booking assigned to this employee
- Other bookings exist (assigned to other employees or unassigned)

**Test Steps:**
1. Navigate to "Employee Bookings" screen
2. Observe bookings list
3. Verify booking details

**Expected Results:**
- ✅ Only bookings assigned to this employee displayed
- ✅ No unassigned bookings visible
- ✅ No bookings assigned to other employees visible
- ✅ Booking details correct

**Backend Validation:**
```sql
-- Verify only employee's bookings returned
SELECT COUNT(*) FROM bookings 
WHERE assigned_employee_id = {employee_user_id};
-- Compare with API response count
```
**API Check:**
```
GET /api/bookings/employee
Headers: Authorization: Bearer {employee_token}
Expected: 200 OK, returns only employee's assigned bookings
```

**UI Checks:**
- ✅ "Employee Bookings" screen accessible
- ✅ Only assigned bookings shown
- ✅ Empty state if no bookings assigned

---

#### TC-E-002: View Booking Details (Assigned)
**Objective:** Verify employee can view details of assigned bookings

**Preconditions:**
- Logged in as employee
- Employee has at least 1 assigned booking

**Test Steps:**
1. Navigate to Employee Bookings
2. Tap on a booking card
3. Observe booking details screen

**Expected Results:**
- ✅ Booking details screen opens
- ✅ Shows: customer info, car details, dates, status
- ✅ All information correct
- ✅ Can see customer name and contact

**Backend Validation:**
```sql
-- Verify booking is assigned to employee
SELECT * FROM bookings 
WHERE id = {booking_id} AND assigned_employee_id = {employee_user_id};
Expected: 1 row returned
```
**API Check:**
```
GET /api/bookings/{bookingId}
Headers: Authorization: Bearer {employee_token}
Expected: 200 OK, returns booking details
```

**UI Checks:**
- ✅ All fields populated
- ✅ Customer information visible
- ✅ Car details correct

---

#### TC-E-003: Update Booking Status (If Allowed)
**Objective:** Verify employee can update booking status

**Preconditions:**
- Logged in as employee
- Employee has assigned booking with status "confirmed"

**Test Steps:**
1. Open booking details
2. Check for status update options
3. Update status to "active"
4. Verify status change

**Expected Results:**
- ✅ Status update buttons/options visible
- ✅ Can change status (if allowed by business rules)
- ✅ Status updated in database
- ✅ UI reflects new status

**Backend Validation:**
```sql
-- Verify status updated
SELECT status FROM bookings 
WHERE id = {booking_id} AND assigned_employee_id = {employee_user_id};
Expected: status = 'active'
```
**API Check:**
```
PATCH /api/bookings/{id}/status
Headers: Authorization: Bearer {employee_token}
Body: {"status": "active"}
Expected: 200 OK
```

**UI Checks:**
- ✅ Status badge updates
- ✅ Success message shown
- ✅ Status change reflected immediately

---

#### TC-E-004: View Available Cars (Read-Only)
**Objective:** Verify employee can view cars but not favorite them

**Preconditions:**
- Logged in as employee
- Cars exist in database

**Test Steps:**
1. Navigate to Cars List screen
2. Observe car cards
3. Check for heart icon
4. Tap car to view details
5. Check AppBar for heart icon

**Expected Results:**
- ✅ Cars list displays correctly
- ✅ Can view car details
- ❌ Heart icon NOT visible on car cards
- ❌ Heart icon NOT visible in Car Details AppBar
- ✅ Can browse cars (read-only)

**Backend Validation:**
```sql
-- Verify cars are accessible
SELECT COUNT(*) FROM cars;
-- Compare with displayed count
```
**API Check:**
```
GET /api/cars
Headers: Authorization: Bearer {employee_token}
Expected: 200 OK, returns list of cars
```

**UI Checks:**
- ✅ Cars display correctly
- ❌ No heart icon visible
- ✅ Car details accessible

---

#### TC-E-005: View Profile
**Objective:** Verify employee can view and update their profile

**Preconditions:**
- Logged in as employee

**Test Steps:**
1. Navigate to Profile screen
2. Observe profile data
3. Update name, email, phone
4. Save changes

**Expected Results:**
- ✅ Profile data loads correctly
- ✅ Can update name, email, phone
- ✅ Changes saved successfully
- ✅ Role displays as "Employee"

**Backend Validation:**
```sql
-- Verify profile updated
SELECT name, email, phone, role FROM users WHERE id = {employee_user_id};
Expected: Updated values, role = 'employee'
```
**API Check:**
```
PUT /api/users/me
Headers: Authorization: Bearer {employee_token}
Body: {name, email, phone}
Expected: 200 OK
```

**UI Checks:**
- ✅ Profile form works
- ✅ Role badge shows "Employee"
- ✅ Changes persist

---

### ❌ EMPLOYEE NEGATIVE TEST CASES

#### TC-E-N-001: Cannot See Favorite Icon
**Objective:** Verify employee cannot see or use favorite heart icon

**Preconditions:**
- Logged in as employee
- On Cars List or Car Details screen

**Test Steps:**
1. Navigate to Cars List
2. Check car cards for heart icon
3. Navigate to Car Details
4. Check AppBar for heart icon
5. Try API: `POST /api/favorites/{carId}`

**Expected Results:**
- ❌ Heart icon NOT visible on car cards
- ❌ Heart icon NOT visible in Car Details AppBar
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Employee should not have favorites
SELECT COUNT(*) FROM favorites WHERE user_id = {employee_user_id};
Expected: 0 (or employee cannot create favorites)
```
**API Check:**
```
POST /api/favorites/{carId}
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden, {"message": "Access denied. Only customers can add favorites."}
```

**UI Checks:**
- ❌ No heart icon visible anywhere
- ❌ Cannot favorite cars

---

#### TC-E-N-002: Cannot Access Favorites Screen
**Objective:** Verify employee cannot access favorites

**Preconditions:**
- Logged in as employee

**Test Steps:**
1. Check bottom navigation
2. Try to navigate to Favorites screen
3. Try API: `GET /api/favorites`

**Expected Results:**
- ❌ "Favorites" tab NOT visible in navigation
- ❌ Cannot access Favorites screen
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Employee should not access favorites
```
**API Check:**
```
GET /api/favorites
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden, {"message": "Access denied. Favorites are only available for customers."}
```

**UI Checks:**
- ❌ No Favorites tab in navigation
- ❌ Cannot access favorites screen

---

#### TC-E-N-003: Cannot See "My Bookings" (Customer View)
**Objective:** Verify employee cannot access customer "My Bookings"

**Preconditions:**
- Logged in as employee

**Test Steps:**
1. Check bottom navigation
2. Try to access "My Bookings" screen
3. Try API: `GET /api/bookings?customerId={employee_user_id}`

**Expected Results:**
- ❌ "My Bookings" tab NOT visible
- ❌ If accessed directly, shows error or redirects
- ❌ API may return 403 or empty list

**Backend Validation:**
```sql
-- Employee should not see customer bookings view
```
**API Check:**
```
GET /api/bookings?customerId={employee_user_id}
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden OR empty list (depending on implementation)
```

**UI Checks:**
- ❌ No "My Bookings" tab
- ❌ Cannot access customer bookings screen

---

#### TC-E-N-004: Cannot See Unassigned Bookings
**Objective:** Verify employee cannot see bookings not assigned to them

**Preconditions:**
- Logged in as employee
- Unassigned bookings exist
- Bookings assigned to other employees exist

**Test Steps:**
1. Navigate to Employee Bookings
2. Count displayed bookings
3. Check database for total bookings

**Expected Results:**
- ❌ Only assigned bookings visible
- ❌ Unassigned bookings NOT visible
- ❌ Other employees' bookings NOT visible

**Backend Validation:**
```sql
-- Verify only employee's bookings returned
SELECT COUNT(*) FROM bookings WHERE assigned_employee_id = {employee_user_id};
-- Compare with API response
-- Total bookings count should be higher
SELECT COUNT(*) FROM bookings;
-- Should be > employee's assigned count
```
**API Check:**
```
GET /api/bookings/employee
Headers: Authorization: Bearer {employee_token}
Expected: 200 OK, returns only employee's assigned bookings
```

**UI Checks:**
- ✅ Only assigned bookings shown
- ❌ No unassigned bookings
- ❌ No other employees' bookings

---

#### TC-E-N-005: Cannot Create Bookings
**Objective:** Verify employee cannot create bookings

**Preconditions:**
- Logged in as employee
- Car exists

**Test Steps:**
1. Navigate to Car Details
2. Check for "Book Now" button
3. Try API: `POST /api/bookings`

**Expected Results:**
- ❌ "Book Now" button NOT visible (or disabled)
- ❌ Cannot create bookings
- ❌ API returns 403 if called directly

**Backend Validation:**
```sql
-- Employee should not create bookings as customer
-- Check if employee can create bookings (business rule dependent)
```
**API Check:**
```
POST /api/bookings
Headers: Authorization: Bearer {employee_token}
Body: {carId, pickupDatetime, ...}
Expected: 403 Forbidden (if restricted) OR booking created with employee as customer
```

**UI Checks:**
- ❌ No "Book Now" button (or disabled)
- ❌ Cannot access booking form

---

#### TC-E-N-006: Cannot Manage Employees
**Objective:** Verify employee cannot access employee management

**Preconditions:**
- Logged in as employee

**Test Steps:**
1. Check navigation for "Manage Employees"
2. Try API: `GET /api/users/employees`
3. Try API: `POST /api/users/employees`

**Expected Results:**
- ❌ "Manage Employees" NOT visible
- ❌ Cannot access employee list
- ❌ API returns 403 or empty list

**Backend Validation:**
```sql
-- Employee should not manage other employees
```
**API Check:**
```
GET /api/users/employees
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden (if secured) OR list (if read-only allowed)
```

**UI Checks:**
- ❌ No employee management UI
- ❌ Cannot create/edit/delete employees

---

#### TC-E-N-007: Cannot Access Manager Dashboard
**Objective:** Verify employee cannot access manager features

**Preconditions:**
- Logged in as employee

**Test Steps:**
1. Check navigation
2. Try to access manager dashboard
3. Try API: `GET /api/statistics`

**Expected Results:**
- ❌ Manager Dashboard NOT in navigation
- ❌ Cannot access manager screens
- ❌ Statistics API may return 403 or limited data

**Backend Validation:**
```sql
-- Employee should not access manager endpoints
```
**API Check:**
```
GET /api/statistics
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden OR limited data
```

**UI Checks:**
- ❌ No manager navigation items
- ❌ Cannot access manager screens

---

## 👑 MANAGER ROLE TEST CASES

### Preconditions
- User with role `manager` exists
- User is logged in as manager
- JWT token is valid
- Multiple bookings exist (assigned and unassigned)
- Multiple employees exist

---

### ✅ MANAGER POSITIVE TEST CASES

#### TC-M-001: View All Bookings (Employee Bookings View)
**Objective:** Verify manager can see all bookings with assigned employees

**Preconditions:**
- Logged in as manager
- Multiple bookings exist (some assigned, some unassigned)

**Test Steps:**
1. Navigate to "Employee Bookings" from dashboard
2. Observe bookings list
3. Verify all assigned bookings visible

**Expected Results:**
- ✅ All bookings with assigned employees displayed
- ✅ Can see bookings assigned to different employees
- ✅ Booking details correct
- ✅ Can filter or view by employee (if feature exists)

**Backend Validation:**
```sql
-- Verify all assigned bookings returned
SELECT COUNT(*) FROM bookings WHERE assigned_employee_id IS NOT NULL;
-- Compare with API response count
```
**API Check:**
```
GET /api/bookings/employee
Headers: Authorization: Bearer {manager_token}
Expected: 200 OK, returns ALL bookings with assigned employees
```

**UI Checks:**
- ✅ All assigned bookings visible
- ✅ Can see different employees' bookings
- ✅ Booking details correct

---

#### TC-M-002: View All Bookings (Unfiltered)
**Objective:** Verify manager can view all bookings without filters

**Preconditions:**
- Logged in as manager
- Multiple bookings exist

**Test Steps:**
1. Try API: `GET /api/bookings` (no filters)
2. Verify all bookings returned

**Expected Results:**
- ✅ All bookings returned (assigned and unassigned)
- ✅ Can see all customers' bookings
- ✅ Complete booking information

**Backend Validation:**
```sql
-- Verify all bookings returned
SELECT COUNT(*) FROM bookings;
-- Compare with API response count
```
**API Check:**
```
GET /api/bookings
Headers: Authorization: Bearer {manager_token}
Expected: 200 OK, returns ALL bookings
```

**UI Checks:**
- ✅ All bookings accessible
- ✅ Can view any booking details

---

#### TC-M-003: View Manager Dashboard
**Objective:** Verify manager can access dashboard with statistics

**Preconditions:**
- Logged in as manager

**Test Steps:**
1. Navigate to Manager Dashboard
2. Observe statistics cards
3. Verify numbers are correct

**Expected Results:**
- ✅ Dashboard displays correctly
- ✅ Statistics cards show: Customers, Employees, Cars, Total Bookings, Active Bookings, Cancelled Bookings
- ✅ Numbers match database counts
- ✅ Statistics update when data changes

**Backend Validation:**
```sql
-- Verify statistics match database
SELECT 
  (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
  (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
  (SELECT COUNT(*) FROM cars) AS cars,
  (SELECT COUNT(*) FROM bookings) AS total_bookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS active_bookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelled_bookings;
```
**API Check:**
```
GET /api/statistics
Headers: Authorization: Bearer {manager_token}
Expected: 200 OK, returns statistics object
```

**UI Checks:**
- ✅ All stat cards visible
- ✅ Numbers are accurate
- ✅ Dashboard loads correctly

---

#### TC-M-004: Create Employee
**Objective:** Verify manager can create new employees

**Preconditions:**
- Logged in as manager

**Test Steps:**
1. Navigate to "Manage Employees"
2. Tap "Add Employee" button
3. Fill form:
   - Name: "Test Employee"
   - Email: "test@employee.com"
   - Phone: "0599999999"
   - Password: "password123"
   - Job Title: "Sales Representative"
4. Submit form
5. Verify employee created

**Expected Results:**
- ✅ Add Employee form displays
- ✅ Employee created successfully
- ✅ Success message shown
- ✅ Employee appears in employees list
- ✅ Employee can login with new credentials

**Backend Validation:**
```sql
-- Verify employee created
SELECT * FROM users WHERE email = 'test@employee.com';
Expected: 1 row, role = 'employee'
SELECT * FROM employees WHERE user_id = (SELECT id FROM users WHERE email = 'test@employee.com');
Expected: 1 row
```
**API Check:**
```
POST /api/users/employees
Headers: Authorization: Bearer {manager_token}
Body: {name, email, phone, password, jobTitle}
Expected: 201 Created
```

**UI Checks:**
- ✅ Employee appears in list
- ✅ Can see new employee details
- ✅ Form validation works

---

#### TC-M-005: Update Employee
**Objective:** Verify manager can update employee information

**Preconditions:**
- Logged in as manager
- Employee exists

**Test Steps:**
1. Navigate to Manage Employees
2. Tap edit icon on an employee
3. Update name, email, phone
4. Optionally update password
5. Save changes

**Expected Results:**
- ✅ Edit form opens with current data
- ✅ Can update fields
- ✅ Changes saved successfully
- ✅ Updated data reflected in list

**Backend Validation:**
```sql
-- Verify employee updated
SELECT name, email, phone FROM users WHERE id = {employee_id};
Expected: Updated values match input
```
**API Check:**
```
PUT /api/users/employees/{id}
Headers: Authorization: Bearer {manager_token}
Body: {name, email, phone, password (optional)}
Expected: 200 OK
```

**UI Checks:**
- ✅ Form pre-filled correctly
- ✅ Changes save successfully
- ✅ List updates immediately

---

#### TC-M-006: Delete Employee
**Objective:** Verify manager can delete employees

**Preconditions:**
- Logged in as manager
- Employee exists
- Employee has assigned bookings (test reassignment)

**Test Steps:**
1. Navigate to Manage Employees
2. Tap delete icon on an employee
3. Confirm deletion
4. Verify employee deleted
5. Check if bookings were reassigned

**Expected Results:**
- ✅ Confirmation dialog appears
- ✅ Employee deleted successfully
- ✅ If employee had bookings, they are reassigned to another employee
- ✅ Employee removed from list
- ✅ Success message shows reassignment info

**Backend Validation:**
```sql
-- Verify employee deleted
SELECT * FROM users WHERE id = {employee_id};
Expected: 0 rows returned
-- If had bookings, verify reassignment
SELECT assigned_employee_id FROM bookings WHERE assigned_employee_id = {deleted_employee_id};
Expected: 0 rows (all reassigned)
```
**API Check:**
```
DELETE /api/users/employees/{id}
Headers: Authorization: Bearer {manager_token}
Expected: 200 OK, {"message": "Employee deleted successfully. X booking(s) were reassigned..."}
```

**UI Checks:**
- ✅ Confirmation dialog works
- ✅ Employee removed from list
- ✅ Reassignment message shown (if applicable)

---

#### TC-M-007: Manage Cars (Add)
**Objective:** Verify manager can add new cars

**Preconditions:**
- Logged in as manager

**Test Steps:**
1. Navigate to "Manage Cars"
2. Tap "Add Car" button
3. Fill car form:
   - Brand, Model, Year
   - Type, Plate Number
   - Daily Price
   - Status, Seats, Transmission, Fuel Type
4. Submit form

**Expected Results:**
- ✅ Car form displays
- ✅ Car created successfully
- ✅ Success message shown
- ✅ Car appears in cars list
- ✅ Car visible to all users

**Backend Validation:**
```sql
-- Verify car created
SELECT * FROM cars WHERE plate_number = '{plate_number}';
Expected: 1 row returned
```
**API Check:**
```
POST /api/cars
Headers: Authorization: Bearer {manager_token}
Body: {brand, model, year, type, plateNumber, dailyPrice, ...}
Expected: 201 Created
```

**UI Checks:**
- ✅ Car appears in list
- ✅ Can view car details
- ✅ Form validation works

---

#### TC-M-008: Manage Cars (Update)
**Objective:** Verify manager can update car information

**Preconditions:**
- Logged in as manager
- Car exists

**Test Steps:**
1. Navigate to Manage Cars
2. Tap on a car
3. Update car details (price, status, etc.)
4. Save changes

**Expected Results:**
- ✅ Edit form opens
- ✅ Can update car fields
- ✅ Changes saved successfully
- ✅ Updated car visible in list

**Backend Validation:**
```sql
-- Verify car updated
SELECT * FROM cars WHERE id = {car_id};
Expected: Updated values match input
```
**API Check:**
```
PUT /api/cars/{id}
Headers: Authorization: Bearer {manager_token}
Body: {brand, model, dailyPrice, status, ...}
Expected: 200 OK
```

**UI Checks:**
- ✅ Form pre-filled correctly
- ✅ Changes save successfully
- ✅ List updates immediately

---

#### TC-M-009: Manage Cars (Delete)
**Objective:** Verify manager can delete cars

**Preconditions:**
- Logged in as manager
- Car exists (preferably without active bookings)

**Test Steps:**
1. Navigate to Manage Cars
2. Tap delete on a car
3. Confirm deletion
4. Verify car deleted

**Expected Results:**
- ✅ Confirmation dialog appears
- ✅ Car deleted successfully
- ✅ Car removed from list
- ✅ Car no longer visible to users

**Backend Validation:**
```sql
-- Verify car deleted
SELECT * FROM cars WHERE id = {car_id};
Expected: 0 rows returned
```
**API Check:**
```
DELETE /api/cars/{id}
Headers: Authorization: Bearer {manager_token}
Expected: 200 OK
```

**UI Checks:**
- ✅ Car removed from list
- ✅ Success message shown
- ✅ Car no longer accessible

---

#### TC-M-010: Update Booking Status
**Objective:** Verify manager can update any booking status

**Preconditions:**
- Logged in as manager
- Booking exists

**Test Steps:**
1. Navigate to booking details
2. Update booking status
3. Verify status change

**Expected Results:**
- ✅ Can update booking status
- ✅ Status updated successfully
- ✅ Changes reflected in database
- ✅ UI updates immediately

**Backend Validation:**
```sql
-- Verify status updated
SELECT status FROM bookings WHERE id = {booking_id};
Expected: Updated status value
```
**API Check:**
```
PATCH /api/bookings/{id}/status
Headers: Authorization: Bearer {manager_token}
Body: {"status": "confirmed"}
Expected: 200 OK
```

**UI Checks:**
- ✅ Status badge updates
- ✅ Success message shown
- ✅ Status change reflected

---

### ❌ MANAGER NEGATIVE TEST CASES

#### TC-M-N-001: Cannot See Favorite Icon
**Objective:** Verify manager cannot see or use favorite heart icon

**Preconditions:**
- Logged in as manager
- On Cars List or Car Details screen

**Test Steps:**
1. Navigate to Cars List
2. Check car cards for heart icon
3. Navigate to Car Details
4. Check AppBar for heart icon
5. Try API: `POST /api/favorites/{carId}`

**Expected Results:**
- ❌ Heart icon NOT visible on car cards
- ❌ Heart icon NOT visible in Car Details AppBar
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Manager should not have favorites
SELECT COUNT(*) FROM favorites WHERE user_id = {manager_user_id};
Expected: 0 (or manager cannot create favorites)
```
**API Check:**
```
POST /api/favorites/{carId}
Headers: Authorization: Bearer {manager_token}
Expected: 403 Forbidden, {"message": "Access denied. Only customers can add favorites."}
```

**UI Checks:**
- ❌ No heart icon visible anywhere
- ❌ Cannot favorite cars

---

#### TC-M-N-002: Cannot Access Favorites Screen
**Objective:** Verify manager cannot access favorites

**Preconditions:**
- Logged in as manager

**Test Steps:**
1. Check bottom navigation
2. Try to navigate to Favorites screen
3. Try API: `GET /api/favorites`

**Expected Results:**
- ❌ "Favorites" tab NOT visible in navigation
- ❌ Cannot access Favorites screen
- ❌ API returns 403 Forbidden

**Backend Validation:**
```sql
-- Manager should not access favorites
```
**API Check:**
```
GET /api/favorites
Headers: Authorization: Bearer {manager_token}
Expected: 403 Forbidden, {"message": "Access denied. Favorites are only available for customers."}
```

**UI Checks:**
- ❌ No Favorites tab in navigation
- ❌ Cannot access favorites screen

---

#### TC-M-N-003: Cannot See "My Bookings" (Customer View)
**Objective:** Verify manager cannot access customer "My Bookings"

**Preconditions:**
- Logged in as manager

**Test Steps:**
1. Check bottom navigation
2. Try to access "My Bookings" screen
3. Try API: `GET /api/bookings?customerId={manager_user_id}`

**Expected Results:**
- ❌ "My Bookings" tab NOT visible
- ❌ If accessed directly, shows error or redirects
- ❌ API may return 403 or empty list

**Backend Validation:**
```sql
-- Manager should not see customer bookings view
```
**API Check:**
```
GET /api/bookings?customerId={manager_user_id}
Headers: Authorization: Bearer {manager_token}
Expected: 403 Forbidden OR empty list (depending on implementation)
```

**UI Checks:**
- ❌ No "My Bookings" tab
- ❌ Cannot access customer bookings screen

---

#### TC-M-N-004: Cannot Create Bookings as Customer
**Objective:** Verify manager cannot create bookings (unless business rule allows)

**Preconditions:**
- Logged in as manager
- Car exists

**Test Steps:**
1. Navigate to Car Details
2. Check for "Book Now" button
3. Try API: `POST /api/bookings`

**Expected Results:**
- ❌ "Book Now" button NOT visible (or disabled)
- ❌ Cannot create bookings as customer
- ❌ API may return 403 or allow (business rule dependent)

**Backend Validation:**
```sql
-- Manager should not create bookings as customer (unless allowed)
-- Check business rules
```
**API Check:**
```
POST /api/bookings
Headers: Authorization: Bearer {manager_token}
Body: {carId, pickupDatetime, ...}
Expected: 403 Forbidden (if restricted) OR booking created
```

**UI Checks:**
- ❌ No "Book Now" button (or disabled)
- ❌ Cannot access booking form

---

## 🔒 SECURITY & VALIDATION TEST CASES

### TC-SEC-001: Backend Role Enforcement
**Objective:** Verify backend validates role, not just UI

**Preconditions:**
- Valid JWT tokens for each role

**Test Steps:**
1. Use Customer token to call Employee endpoint: `GET /api/bookings/employee`
2. Use Employee token to call Manager endpoint: `GET /api/statistics`
3. Use Manager token to call Customer endpoint: `GET /api/favorites`
4. Use Customer token to call Employee management: `POST /api/users/employees`

**Expected Results:**
- ❌ Customer → Employee endpoint: 403 Forbidden
- ❌ Employee → Manager endpoint: 403 Forbidden (if secured)
- ❌ Manager → Customer endpoint: 403 Forbidden
- ❌ Customer → Employee management: 403 Forbidden

**Backend Validation:**
```sql
-- Verify role checks in backend code
-- Check controller methods have role validation
```
**API Checks:**
```
GET /api/bookings/employee
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden

GET /api/statistics
Headers: Authorization: Bearer {employee_token}
Expected: 403 Forbidden (if secured)

GET /api/favorites
Headers: Authorization: Bearer {manager_token}
Expected: 403 Forbidden

POST /api/users/employees
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden
```

---

### TC-SEC-002: Direct URL Access Blocking
**Objective:** Verify direct URL/navigation access is blocked

**Preconditions:**
- Logged in as each role

**Test Steps:**
1. As Employee: Try to navigate directly to `/my-bookings` screen
2. As Manager: Try to navigate directly to `/my-bookings` screen
3. As Customer: Try to navigate directly to `/employee-bookings` screen
4. As Employee: Try to navigate directly to `/manager-dashboard` screen

**Expected Results:**
- ❌ Employee → My Bookings: Redirected or error shown
- ❌ Manager → My Bookings: Redirected or error shown
- ❌ Customer → Employee Bookings: Redirected or error shown
- ❌ Employee → Manager Dashboard: Redirected or error shown

**UI Checks:**
- ❌ Access denied message shown
- ❌ User redirected to appropriate screen
- ❌ No unauthorized data displayed

---

### TC-SEC-003: Database Query Filtering
**Objective:** Verify database queries are filtered by role

**Preconditions:**
- Multiple users and bookings exist

**Test Steps:**
1. As Customer A: Call `GET /api/bookings?customerId={customer_a_id}`
2. As Customer A: Try `GET /api/bookings?customerId={customer_b_id}`
3. As Employee: Call `GET /api/bookings/employee`
4. Verify query results

**Expected Results:**
- ✅ Customer A → Own bookings: Returns Customer A's bookings only
- ❌ Customer A → Customer B's bookings: Returns 403 or only Customer A's bookings
- ✅ Employee → Employee bookings: Returns only employee's assigned bookings

**Backend Validation:**
```sql
-- Verify queries are filtered
-- Customer A should only see their bookings
SELECT COUNT(*) FROM bookings WHERE customer_id = {customer_a_id};
-- Compare with API response

-- Employee should only see assigned bookings
SELECT COUNT(*) FROM bookings WHERE assigned_employee_id = {employee_user_id};
-- Compare with API response
```

---

### TC-SEC-004: JWT Token Validation
**Objective:** Verify JWT tokens are validated and role is extracted correctly

**Preconditions:**
- Valid and invalid tokens

**Test Steps:**
1. Call API without token
2. Call API with invalid token
3. Call API with expired token
4. Call API with valid token but wrong role

**Expected Results:**
- ❌ No token: 401 Unauthorized
- ❌ Invalid token: 401 Unauthorized
- ❌ Expired token: 401 Unauthorized
- ❌ Wrong role: 403 Forbidden

**API Checks:**
```
GET /api/bookings/employee
Headers: (no Authorization)
Expected: 401 Unauthorized

GET /api/bookings/employee
Headers: Authorization: Bearer invalid_token
Expected: 401 Unauthorized

GET /api/bookings/employee
Headers: Authorization: Bearer {customer_token}
Expected: 403 Forbidden
```

---

### TC-SEC-005: Data Isolation
**Objective:** Verify data is properly isolated between roles

**Preconditions:**
- Multiple users with different roles
- Data exists for each role

**Test Steps:**
1. Customer A creates booking
2. Verify Employee cannot see Customer A's booking (unless assigned)
3. Verify Manager can see all bookings
4. Customer A favorites a car
5. Verify Employee/Manager cannot see Customer A's favorites

**Expected Results:**
- ✅ Customer A's booking visible only to Customer A and assigned Employee/Manager
- ✅ Customer A's favorites visible only to Customer A
- ✅ Data properly isolated by role

**Backend Validation:**
```sql
-- Verify data isolation
-- Customer A's booking
SELECT * FROM bookings WHERE customer_id = {customer_a_id};
-- Employee should only see if assigned
SELECT * FROM bookings WHERE assigned_employee_id = {employee_user_id} AND customer_id = {customer_a_id};
-- Manager should see all
SELECT * FROM bookings;
```

---

## 🔄 REGRESSION TEST CASES

### TC-REG-001: Role Persistence After Login
**Objective:** Verify role is correctly stored and retrieved after login

**Preconditions:**
- User logs in

**Test Steps:**
1. Login as Customer
2. Close app
3. Reopen app
4. Verify role is still Customer
5. Verify UI shows Customer features only

**Expected Results:**
- ✅ Role persists after app restart
- ✅ Correct UI elements visible
- ✅ Correct API access allowed

---

### TC-REG-002: Role Change Detection
**Objective:** Verify app detects role changes (if user role changed in database)

**Preconditions:**
- User logged in
- User role changed in database

**Test Steps:**
1. Login as Customer
2. Change user role to Employee in database
3. Make API call
4. Verify app handles role change

**Expected Results:**
- ✅ App may need re-login to detect role change
- ✅ Or API returns error if role mismatch
- ✅ User prompted to re-login

---

### TC-REG-003: Multiple Role Sessions
**Objective:** Verify app handles multiple role logins correctly

**Preconditions:**
- Multiple devices or sessions

**Test Steps:**
1. Login as Customer on Device A
2. Login as Employee on Device B
3. Verify each device shows correct UI
4. Verify API calls use correct tokens

**Expected Results:**
- ✅ Each device shows role-appropriate UI
- ✅ API calls use correct tokens
- ✅ No data leakage between sessions

---

## 📊 TEST EXECUTION SUMMARY

### Test Coverage

| Role | Positive Tests | Negative Tests | Security Tests | Total |
|------|---------------|----------------|----------------|-------|
| **Customer** | 8 | 6 | - | 14 |
| **Employee** | 5 | 7 | - | 12 |
| **Manager** | 10 | 4 | - | 14 |
| **Security** | - | - | 5 | 5 |
| **Regression** | - | - | 3 | 3 |
| **TOTAL** | 23 | 17 | 8 | **48** |

---

## ✅ ACCEPTANCE CRITERIA

### Must Pass All:
- ✅ Customer can only see their own bookings
- ✅ Employee can only see assigned bookings
- ✅ Manager can see all bookings
- ✅ Favorite icon only visible to customers
- ✅ My Bookings only accessible to customers
- ✅ Employee Bookings accessible to employees and managers
- ✅ Backend enforces role-based access (not just UI)
- ✅ API returns 403 for unauthorized access
- ✅ Direct URL access is blocked
- ✅ Database queries are filtered by role

---

## 🚀 QUICK TEST CHECKLIST

### Customer Quick Test (5 min)
- [ ] Can view cars
- [ ] Heart icon visible and works
- [ ] Can create booking
- [ ] My Bookings shows only own bookings
- [ ] Cannot see Employee Bookings
- [ ] Cannot see Manager Dashboard

### Employee Quick Test (5 min)
- [ ] Employee Bookings shows only assigned bookings
- [ ] Heart icon NOT visible
- [ ] Cannot access My Bookings
- [ ] Cannot access Favorites
- [ ] Cannot manage employees

### Manager Quick Test (5 min)
- [ ] Dashboard shows statistics
- [ ] Can see all bookings (Employee Bookings view)
- [ ] Can create/edit/delete employees
- [ ] Can manage cars
- [ ] Heart icon NOT visible
- [ ] Cannot access My Bookings
- [ ] Cannot access Favorites

---

## 📝 NOTES

- All API calls require valid JWT token in `Authorization: Bearer {token}` header
- Role is extracted from JWT token on backend
- Frontend uses `StorageService` to get role from stored session
- Database queries should always filter by role/user ID
- UI elements should be conditionally rendered based on role
- Backend should validate role even if frontend is bypassed

---

**END OF TEST CASES DOCUMENT**
