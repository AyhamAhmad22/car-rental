# Statistics Dashboard - Real Data Guide

## **How It Works**

The Manager Dashboard shows **REAL data** from your database, not static numbers. Every time you open the app, it fetches fresh data from the backend.

### **Data Flow:**

1. **Flutter App** → Calls `/api/statistics` endpoint
2. **Backend** → Queries database for counts:
   - Counts users with `role='customer'`
   - Counts users with `role='employee'`
   - Counts all cars
   - Counts all bookings
   - Counts bookings with `status='active'`
   - Counts bookings with `status='cancelled'`
3. **Database** → Returns real numbers
4. **Dashboard** → Displays the numbers in cards

---

## **To See Real Numbers:**

### **Step 1: Create Users & Data**

1. **Create users via Postman** (see `POSTMAN_SETUP.md`)
   - Manager: 1
   - Employees: 3
   - Customers: 5

2. **Run `sample_data.sql`** in MySQL Workbench
   - This adds locations, cars, and bookings

### **Step 2: Verify Data in Database**

Run this SQL to check your booking counts:

```sql
SELECT 
  'Total Bookings' AS Type, COUNT(*) AS Count FROM bookings
UNION ALL
SELECT 'Active Bookings', COUNT(*) FROM bookings WHERE status = 'active'
UNION ALL
SELECT 'Cancelled Bookings', COUNT(*) FROM bookings WHERE status = 'cancelled';
```

**Expected Results:**
- Total Bookings: 5+ (depending on sample data)
- Active Bookings: 2
- Cancelled Bookings: 2

### **Step 3: Restart Backend**

```bash
cd car-rental-backend
mvn spring-boot:run
```

### **Step 4: Open Flutter App**

1. Login as manager (`ali@manager.com` / `password123`)
2. Dashboard will automatically fetch and display:
   - **Customers:** Number of customers in database
   - **Employees:** Number of employees in database
   - **Cars:** Number of cars in database
   - **Total Bookings:** All bookings count
   - **Active Bookings:** Bookings with status='active'
   - **Cancelled Bookings:** Bookings with status='cancelled'

---

## **The Numbers Update Automatically!**

- **Every time you open the app** → Fresh data is fetched
- **Pull to refresh** → Updates statistics
- **When you add/delete data** → Numbers change automatically
- **Real-time** → Always shows current database state

---

## **Sample Data Includes:**

After running `sample_data.sql`, you'll have:

- **2 Active Bookings:**
  - Layla → Kia Picanto (currently ongoing)
  - Khalid → Mercedes C-Class (currently ongoing)

- **2 Cancelled Bookings:**
  - Ahmed → Toyota RAV4
  - Sara → Nissan Altima

- **3 Other Bookings:**
  - Ahmed → Toyota Camry (confirmed)
  - Sara → Honda CR-V (confirmed)
  - Omar → BMW X5 (pending)

**Total: 7 bookings** (2 active, 2 cancelled, 3 others)

---

## **Verify It's Working:**

### **Test 1: Check Backend Endpoint**

Open Postman:
```
GET http://localhost:8080/api/statistics
Headers: Authorization: Bearer YOUR_MANAGER_TOKEN
```

You should see:
```json
{
  "customers": 5,
  "employees": 3,
  "cars": 12,
  "totalBookings": 7,
  "activeBookings": 2,
  "cancelledBookings": 2
}
```

### **Test 2: Add a New Booking**

1. Create a booking through the app
2. Pull to refresh the dashboard
3. **Total Bookings** should increase by 1!

### **Test 3: Cancel a Booking**

1. Cancel a booking (change status to 'cancelled')
2. Pull to refresh the dashboard
3. **Cancelled Bookings** should increase!

---

## **If Numbers Show 0:**

1. **Check if data exists:**
   ```sql
   SELECT COUNT(*) FROM users WHERE role = 'customer';
   SELECT COUNT(*) FROM bookings;
   ```

2. **Check if backend is running:**
   - Backend must be running on `http://localhost:8080`

3. **Check if you're logged in:**
   - Statistics endpoint requires authentication
   - Make sure you're logged in as manager

4. **Check backend logs:**
   - Look for errors when calling `/api/statistics`

---

## **Summary:**

- Statistics are **100% real** from database
- Updates **automatically** when you open app
- Pull to refresh to **update manually**
- Numbers change when you **add/delete data**
- **No static numbers** - everything is dynamic!

Your dashboard is now showing **real-time statistics** from your database!
