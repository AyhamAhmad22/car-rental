# Quick Testing Checklist: Employee & Manager

## Employee Role Testing

### Login
- [ ] Login with `mohammed@employee.com` / `password123`
- [ ] Redirected to Employee Bookings screen
- [ ] Bottom navigation shows: Dashboard, Cars, Bookings, Profile

### View Assigned Bookings
- [ ] Assigned bookings list displayed
- [ ] Booking cards show customer, car, dates, status
- [ ] Refresh button works
- [ ] Can tap booking to see details

### Booking Management
- [ ] Booking details screen opens
- [ ] Full booking info displayed (customer, car, dates, price)
- [ ] "Check In" button works (if pending/confirmed)
- [ ] "Check Out" button works (if active)
- [ ] "Update Status" works
- [ ] Status updates in UI and database

### Other Features
- [ ] Can browse cars (Cars tab)
- [ ] Can view profile (Profile tab)
- [ ] Can edit profile
- [ ] Logout works

---

## Manager Role Testing

### Login
- [ ] Login with `ali@manager.com` / `password123`
- [ ] Redirected to Manager Dashboard
- [ ] Statistics cards displayed

### Dashboard Statistics
- [ ] Customers count shows (should be 6+)
- [ ] Employees count shows (should be 4+)
- [ ] Cars count shows (should be 4+)
- [ ] Total Bookings shows
- [ ] Active Bookings shows (should be 2+)
- [ ] Cancelled Bookings shows (should be 2+)
- [ ] Pull to refresh works
- [ ] Numbers match database

### Manage Cars
- [ ] "Manage Cars" button opens screen
- [ ] All cars listed
- [ ] "Add Car" button works
- [ ] Add new car succeeds
- [ ] Edit car works
- [ ] Delete car works
- [ ] Car list updates after changes

### Manage Employees
- [ ] "Manage Employees" button opens screen
- [ ] All employees listed
- [ ] "Add Employee" button works
- [ ] Add new employee succeeds
- [ ] Employee list updates

### Bookings Management
- [ ] Can view all bookings (Bookings tab)
- [ ] Booking details show full info
- [ ] Can update booking status
- [ ] Can assign employee to booking

### Profile
- [ ] Profile displays manager info
- [ ] Edit profile works
- [ ] Logout works

---

## Quick Database Checks

### Employee Bookings
```sql
SELECT COUNT(*) FROM bookings 
WHERE assigned_employee_id = (SELECT id FROM users WHERE email = 'mohammed@employee.com');
```

### Manager Statistics
```sql
SELECT 
  (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
  (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
  (SELECT COUNT(*) FROM cars) AS cars,
  (SELECT COUNT(*) FROM bookings) AS totalBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS activeBookings,
  (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelledBookings;
```

---

## Test Credentials

**Employee:**
- Email: `mohammed@employee.com`
- Password: `password123`

**Manager:**
- Email: `ali@manager.com`
- Password: `password123`

---

**For detailed steps, see:** `EMPLOYEE_MANAGER_TESTING_SCENARIO.md`
