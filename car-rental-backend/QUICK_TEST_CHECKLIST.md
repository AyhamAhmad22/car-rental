# Quick Test Checklist

Use this checklist to quickly verify all features work.

---

## Setup
- [ ] Backend running (`mvn spring-boot:run`)
- [ ] Flutter app running (`flutter run`)
- [ ] Database has data (run verification queries)

---

## CUSTOMER Test (5 minutes)

**Login:** `ahmed@customer.com` / `password123`

- [ ] Can login successfully
- [ ] Can browse cars list
- [ ] Can view car details
- [ ] Can make a booking
- [ ] Can view "My Bookings"
- [ ] Can view booking details
- [ ] Can cancel a booking (optional)
- [ ] Can view profile
- [ ] Can logout

**Result:** ✅ All customer features work

---

## EMPLOYEE Test (5 minutes)

**Login:** `mohammed@employee.com` / `password123`

- [ ] Can login successfully
- [ ] Can view assigned bookings
- [ ] Can view booking details
- [ ] Can check in a booking
- [ ] Can check out a booking
- [ ] Can update booking status
- [ ] Can view profile
- [ ] Can logout

**Result:** ✅ All employee features work

---

## MANAGER Test (10 minutes)

**Login:** `ali@manager.com` / `password123`

- [ ] Can login successfully
- [ ] Dashboard shows real statistics:
  - [ ] Customers count (6+)
  - [ ] Employees count (4+)
  - [ ] Cars count (4+)
  - [ ] Total Bookings count
  - [ ] Active Bookings (2)
  - [ ] Cancelled Bookings (2)
- [ ] Can pull to refresh statistics
- [ ] Can manage cars:
  - [ ] View cars list
  - [ ] Add new car
  - [ ] Edit car
  - [ ] Delete car (optional)
- [ ] Can manage employees:
  - [ ] View employees list
  - [ ] View employee details
  - [ ] Add new employee
- [ ] Can view employee bookings
- [ ] Can view profile
- [ ] Can logout

**Result:** ✅ All manager features work

---

## Data Verification (2 minutes)

Run in MySQL:
```sql
SELECT 
  (SELECT COUNT(*) FROM users WHERE role = 'customer') AS customers,
  (SELECT COUNT(*) FROM users WHERE role = 'employee') AS employees,
  (SELECT COUNT(*) FROM cars) AS cars,
  (SELECT COUNT(*) FROM bookings WHERE status = 'active') AS active,
  (SELECT COUNT(*) FROM bookings WHERE status = 'cancelled') AS cancelled;
```

- [ ] Numbers match dashboard statistics
- [ ] All data persists correctly

**Result:** ✅ Data is correct

---

## Final Check

- [ ] No errors in Flutter console
- [ ] No errors in backend logs
- [ ] All screens load correctly
- [ ] Navigation works smoothly
- [ ] All CRUD operations work

**Overall Result:** ✅ Project is 100% functional!

---

## Quick Test Credentials

**Manager:**
- Email: `ali@manager.com`
- Password: `password123`

**Employee:**
- Email: `mohammed@employee.com`
- Password: `password123`

**Customer:**
- Email: `ahmed@customer.com`
- Password: `password123`

**Or check your database:**
```sql
SELECT email, role FROM users ORDER BY role;
```
