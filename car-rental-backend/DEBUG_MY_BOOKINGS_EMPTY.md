# Debug Guide: "My Bookings" Shows Empty

This guide helps you diagnose why bookings aren't showing for the logged-in customer.

---

## Step 1: Check Current User ID in Flutter

**In Flutter App (add temporary debug code):**

Add this to `my_bookings_screen.dart` in `_loadBookings()` method:

```dart
Future<void> _loadBookings() async {
  setState(() => _isLoading = true);
  try {
    final userId = await _storageService.getUserId();
    print('DEBUG: Current User ID: $userId'); // Add this line
    if (userId != null) {
      print('DEBUG: Calling API with customerId: $userId'); // Add this line
      final bookings = await _apiService.getBookings(customerId: userId);
      print('DEBUG: Received ${bookings.length} bookings'); // Add this line
      if (mounted) {
        setState(() => _bookings = bookings);
      }
    } else {
      print('DEBUG: User ID is null!'); // Add this line
    }
  } catch (e) {
    print('DEBUG: Error: $e'); // Add this line
    // ... rest of error handling
  }
}
```

**Check the console output:**
- What is the `userId` value?
- Is it `null` or `0`? (This would be the problem!)
- How many bookings are returned?

---

## Step 2: Check Database - Verify Bookings Exist

**Run this SQL in MySQL Workbench:**

```sql
USE car_rental_db;

-- Check all bookings with customer info
SELECT 
    b.id AS booking_id,
    b.customer_id,
    u.id AS user_id,
    u.name AS customer_name,
    u.email AS customer_email,
    u.role,
    b.car_id,
    c.brand,
    c.model,
    b.status,
    b.total_price,
    b.created_at
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
LEFT JOIN cars c ON b.car_id = c.id
ORDER BY b.created_at DESC;
```

**Expected:** You should see bookings with valid `customer_id` values.

**If you see `customer_id` as NULL:**
- ❌ Problem: Booking creation didn't set customer correctly
- ✅ Solution: Check BookingController.createBooking() - customer should be set

---

## Step 3: Check Specific Customer's Bookings

**Get your logged-in user's email from Flutter, then run:**

```sql
-- Replace 'your-email@customer.com' with the actual email you logged in with
SELECT 
    u.id AS user_id,
    u.name,
    u.email,
    u.role,
    COUNT(b.id) AS booking_count
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.email = 'your-email@customer.com'
GROUP BY u.id, u.name, u.email, u.role;
```

**This shows:**
- Your user ID
- How many bookings you have
- If booking_count is 0, no bookings exist for this user

---

## Step 4: Check Bookings for Specific User ID

**If you know your user ID (from Step 1), run:**

```sql
-- Replace 1 with your actual user ID
SELECT 
    b.id,
    b.customer_id,
    b.car_id,
    b.status,
    b.total_price,
    b.created_at,
    u.email AS customer_email
FROM bookings b
JOIN users u ON b.customer_id = u.id
WHERE b.customer_id = 1  -- Replace with your user ID
ORDER BY b.created_at DESC;
```

**Expected:** Should show all bookings for that customer_id.

**If empty:**
- ❌ Problem: No bookings exist for this customer_id
- ✅ Check: Did the booking creation actually save with this customer_id?

---

## Step 5: Verify Booking Was Created

**Check the most recent booking:**

```sql
SELECT 
    b.id,
    b.customer_id,
    u.email AS customer_email,
    b.car_id,
    b.status,
    b.total_price,
    b.created_at
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
ORDER BY b.created_at DESC
LIMIT 5;
```

**Questions:**
1. Does the most recent booking have a `customer_id`?
2. Does the `customer_id` match your logged-in user ID?
3. What is the booking `status`? (pending, confirmed, active, etc.)

---

## Step 6: Test Backend API Directly

**Use Postman to test the endpoint:**

1. **Get your user ID** (from database or Flutter debug output)
2. **Get your auth token** (from Flutter or login via Postman)
3. **Call the API:**

```
GET http://localhost:8080/api/bookings?customerId=YOUR_USER_ID
Headers:
  Authorization: Bearer YOUR_TOKEN
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "customer": {...},
    "car": {...},
    "status": "pending",
    ...
  }
]
```

**If empty array `[]`:**
- ❌ Problem: Backend query is not finding bookings
- ✅ Check: Does the customer_id in database match the user ID you're querying?

**If error:**
- Check backend logs for the error message

---

## Step 7: Check User ID Mismatch

**Common Issue: User ID stored as 0**

If `user.id` was `null` when saving, Flutter stores `0`:

```dart
// In storage_service.dart line 24:
await prefs.setInt(_userIdKey, user.id ?? 0); // If user.id is null, saves 0!
```

**Check in database:**
```sql
-- Check if any user has ID = 0 (shouldn't exist)
SELECT * FROM users WHERE id = 0;

-- Check what user IDs actually exist
SELECT id, name, email, role FROM users ORDER BY id;
```

**If user ID is 0:**
- ❌ Problem: User ID was null when saving
- ✅ Solution: Fix login/registration to ensure user.id is not null

---

## Step 8: Verify Booking Creation

**After creating a booking, immediately check:**

```sql
-- Get the most recent booking
SELECT 
    b.id,
    b.customer_id,
    u.email AS customer_email,
    b.status,
    b.created_at
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
ORDER BY b.id DESC
LIMIT 1;
```

**Verify:**
- ✅ `customer_id` is NOT NULL
- ✅ `customer_id` matches your logged-in user ID
- ✅ Booking was created successfully

---

## Step 9: Check Backend Query Logic

**The backend query uses:**

```java
if (customerId != null) {
    Optional<User> customer = userRepository.findById(customerId);
    if (customer.isPresent()) {
        bookings = bookingRepository.findByCustomer(customer.get());
    } else {
        bookings = List.of(); // Returns empty if user not found
    }
}
```

**Potential Issues:**
1. **User not found:** If `customerId` doesn't match any user, returns empty
2. **Wrong customer object:** If the User entity doesn't match, query fails

**Test in backend logs:**
- Add logging to see what customerId is received
- Add logging to see if customer is found
- Add logging to see how many bookings are returned

---

## Step 10: Complete Diagnostic Query

**Run this comprehensive check:**

```sql
USE car_rental_db;

-- 1. Check all users
SELECT '=== ALL USERS ===' AS Section;
SELECT id, name, email, role FROM users ORDER BY role, id;

-- 2. Check all bookings with customer info
SELECT '=== ALL BOOKINGS ===' AS Section;
SELECT 
    b.id AS booking_id,
    b.customer_id,
    u.email AS customer_email,
    b.status,
    b.total_price,
    b.created_at
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
ORDER BY b.created_at DESC;

-- 3. Check bookings by role
SELECT '=== BOOKINGS BY CUSTOMER ROLE ===' AS Section;
SELECT 
    u.role,
    COUNT(b.id) AS booking_count
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.role = 'customer'
GROUP BY u.role;

-- 4. Check specific customer bookings (replace email)
SELECT '=== BOOKINGS FOR SPECIFIC CUSTOMER ===' AS Section;
SELECT 
    b.id,
    b.customer_id,
    u.email,
    b.status,
    b.total_price
FROM bookings b
JOIN users u ON b.customer_id = u.id
WHERE u.email = 'ahmed@customer.com'  -- Replace with your email
ORDER BY b.created_at DESC;

-- 5. Check for NULL customer_id
SELECT '=== BOOKINGS WITH NULL CUSTOMER_ID ===' AS Section;
SELECT COUNT(*) AS null_customer_count
FROM bookings
WHERE customer_id IS NULL;
```

---

## Common Issues & Solutions

### Issue 1: User ID is 0 or null

**Symptoms:**
- Flutter debug shows `userId: 0` or `userId: null`
- Bookings query with customerId=0 returns nothing

**Solution:**
- Check login response - ensure `user.id` is not null
- Fix `saveUserData` to handle null IDs properly
- Re-login to get correct user ID

### Issue 2: Customer ID Mismatch

**Symptoms:**
- Bookings exist in database
- But customer_id doesn't match logged-in user ID

**Solution:**
- Verify the user ID used when creating booking
- Check if multiple users exist with similar emails
- Ensure booking is created with correct customer_id

### Issue 3: Booking Status Filter

**Symptoms:**
- Bookings exist but query filters by status

**Solution:**
- Check if backend or Flutter is filtering by status
- Remove status filter to see all bookings

### Issue 4: User Not Found in Backend

**Symptoms:**
- Backend returns empty array
- User exists in database but query fails

**Solution:**
- Verify user ID type (Long vs Integer)
- Check if user exists: `SELECT * FROM users WHERE id = YOUR_ID`
- Add logging to backend to see what's happening

---

## Quick Fix Checklist

- [ ] User ID is stored correctly (not 0 or null)
- [ ] Booking is created with correct customer_id
- [ ] Booking exists in database with customer_id set
- [ ] User ID used in query matches customer_id in booking
- [ ] Backend API returns bookings (test with Postman)
- [ ] Flutter receives the bookings (check network response)
- [ ] No status filter is hiding bookings

---

## Expected Flow

1. **Login:**
   - User logs in → Backend returns User with `id: 5`
   - Flutter saves `userId: 5` to SharedPreferences

2. **Create Booking:**
   - Flutter creates Booking with `customerId: 5`
   - Backend receives `customerId: 5` in BookingRequest
   - Backend loads User with `id: 5`
   - Backend sets `booking.setCustomer(user)` where `user.id = 5`
   - Booking saved with `customer_id = 5`

3. **Fetch Bookings:**
   - Flutter calls `getBookings(customerId: 5)`
   - Backend receives `customerId: 5`
   - Backend loads User with `id: 5`
   - Backend queries `findByCustomer(user)` where `user.id = 5`
   - Returns bookings where `customer_id = 5`

**If any step fails, bookings won't show!**

---

## SQL Queries to Run

**Copy and run these in MySQL Workbench:**

```sql
USE car_rental_db;

-- 1. Show all bookings with customer info
SELECT 
    b.id,
    b.customer_id,
    u.email AS customer_email,
    b.status,
    b.total_price,
    DATE(b.created_at) AS created_date
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
ORDER BY b.created_at DESC;

-- 2. Count bookings per customer
SELECT 
    u.id,
    u.email,
    u.name,
    COUNT(b.id) AS total_bookings
FROM users u
LEFT JOIN bookings b ON u.id = b.customer_id
WHERE u.role = 'customer'
GROUP BY u.id, u.email, u.name
ORDER BY total_bookings DESC;

-- 3. Check for bookings with invalid customer_id
SELECT 
    b.id,
    b.customer_id,
    CASE 
        WHEN u.id IS NULL THEN 'INVALID - Customer not found'
        ELSE 'VALID'
    END AS customer_status
FROM bookings b
LEFT JOIN users u ON b.customer_id = u.id
WHERE u.id IS NULL;
```

---

## Next Steps

After running the diagnostic queries:

1. **If bookings exist but customer_id is wrong:**
   - Fix the booking creation to use correct customer_id
   - Or update existing bookings to correct customer_id

2. **If customer_id is NULL:**
   - Fix BookingController to ensure customer is always set

3. **If user ID is 0:**
   - Fix login to ensure user.id is saved correctly
   - Re-login to get correct user ID

4. **If everything looks correct but still empty:**
   - Check backend logs for errors
   - Test API directly with Postman
   - Check Flutter network response

---

Run these queries and share the results to identify the exact issue!
