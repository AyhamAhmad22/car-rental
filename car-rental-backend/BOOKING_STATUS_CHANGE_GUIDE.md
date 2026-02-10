# 📋 Booking Status Change Guide - Employee & Manager Workflow

## 🎯 Overview

This guide explains how **employees** and **managers** can change booking statuses in the Car Rental App.

---

## 🔄 Booking Status Flow

```
pending → confirmed → active → completed
            ↓
        cancelled
```

**Status Meanings:**
- **pending** - Customer created booking, waiting for confirmation
- **confirmed** - Employee/Manager confirmed the booking
- **active** - Car is currently rented (customer has the car)
- **completed** - Rental period ended, car returned
- **cancelled** - Booking was cancelled

---

## 👨‍💼 EMPLOYEE Workflow

### What Employees Can Do

✅ **View Assigned Bookings:**
- Only see bookings assigned to them
- Endpoint: `GET /api/bookings/employee?employeeId={id}`

✅ **Update Booking Status:**
- Can change status of their assigned bookings
- Endpoint: `PATCH /api/bookings/{id}/status`

### Employee Dashboard Flow

```
1. Employee logs in
   ↓
2. Dashboard shows assigned bookings
   ↓
3. Employee taps a booking
   ↓
4. Booking details screen opens
   ↓
5. Employee can update status
   ↓
6. Status saved to database
```

### Step-by-Step: Employee Updates Status

#### Step 1: Employee Logs In

**Login:**
```http
POST /api/auth/login
{
  "email": "mohammed@employee.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 2,
    "role": "employee",
    ...
  }
}
```

#### Step 2: View Assigned Bookings

**API Call:**
```http
GET /api/bookings/employee?employeeId=2
Authorization: Bearer {employee_token}
```

**Response:**
```json
[
  {
    "id": 1,
    "customer": {...},
    "car": {...},
    "status": "pending",
    "assignedEmployee": {...},
    ...
  }
]
```

**Frontend:**
- Employee sees list of assigned bookings
- Each booking shows: car name, customer, dates, status badge

#### Step 3: Open Booking Details

**Employee taps a booking card:**
- Booking details screen opens
- Shows full booking information
- Shows status update buttons

#### Step 4: Update Status

**Option A: Quick Actions (Buttons)**
- **"Check In"** button → Changes status to `confirmed`
- **"Check Out"** button → Changes status to `completed`

**Option B: Manual Status Selection**
- **"Update Status"** button → Opens status dropdown
- Select new status: `pending`, `confirmed`, `active`, `completed`, `cancelled`

**API Call:**
```http
PATCH /api/bookings/1/status
Authorization: Bearer {employee_token}
Content-Type: application/json

{
  "status": "confirmed"
}
```

**Backend Process:**
1. Validates booking exists
2. Updates status in database
3. **Auto-assigns employee** if status becomes `confirmed` or `active` and no employee assigned
4. Returns updated booking

**Response:**
```json
{
  "id": 1,
  "status": "confirmed",
  "assignedEmployee": {
    "userId": 2,
    "user": {
      "name": "Mohammed Employee"
    }
  },
  ...
}
```

#### Step 5: Verify Status Change

**Check Database:**
```sql
SELECT id, status, assigned_employee_id 
FROM bookings 
WHERE id = 1;
```

**Expected:**
```
id: 1
status: confirmed
assigned_employee_id: 2
```

---

## 👔 MANAGER Workflow

### What Managers Can Do

✅ **View ALL Bookings:**
- See all bookings (no filter needed)
- Endpoint: `GET /api/bookings`

✅ **Filter Bookings:**
- By customer: `?customerId={id}`
- By employee: `?employeeId={id}`
- By status: `?status={status}`

✅ **Update ANY Booking Status:**
- Can update status of any booking (not just assigned ones)
- Endpoint: `PATCH /api/bookings/{id}/status`

### Manager Dashboard Flow

```
1. Manager logs in
   ↓
2. Dashboard shows ALL bookings
   ↓
3. Manager can filter by customer/employee/status
   ↓
4. Manager taps a booking
   ↓
5. Booking details screen opens
   ↓
6. Manager can update status of ANY booking
   ↓
7. Status saved to database
```

### Step-by-Step: Manager Updates Status

#### Step 1: Manager Logs In

**Login:**
```http
POST /api/auth/login
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "role": "manager",
    ...
  }
}
```

#### Step 2: View All Bookings

**API Call:**
```http
GET /api/bookings
Authorization: Bearer {manager_token}
```

**Or with filters:**
```http
GET /api/bookings?status=pending
GET /api/bookings?employeeId=2
GET /api/bookings?customerId=5
```

**Response:**
```json
[
  {
    "id": 1,
    "status": "pending",
    "customer": {...},
    "car": {...},
    "assignedEmployee": null,
    ...
  },
  {
    "id": 2,
    "status": "confirmed",
    ...
  }
]
```

**Frontend:**
- Manager sees ALL bookings
- Can filter by status, customer, employee
- Each booking shows full details

#### Step 3: Open Booking Details

**Manager taps any booking:**
- Booking details screen opens
- Shows full booking information
- Shows status update options

#### Step 4: Update Status

**Manager can:**
- Update status of ANY booking (not just assigned ones)
- Use same buttons/options as employee
- Override employee assignments if needed

**API Call:**
```http
PATCH /api/bookings/1/status
Authorization: Bearer {manager_token}
Content-Type: application/json

{
  "status": "active"
}
```

**Backend Process:**
1. Validates booking exists
2. Updates status in database
3. **Auto-assigns employee** if status becomes `confirmed` or `active` and no employee assigned
4. Returns updated booking

**Response:**
```json
{
  "id": 1,
  "status": "active",
  "assignedEmployee": {
    "userId": 2,
    "user": {
      "name": "Mohammed Employee"
    }
  },
  ...
}
```

---

## 🔄 Auto-Assignment Logic

### When Employee Gets Assigned

**Automatic Assignment Happens When:**
1. Booking status changes to `confirmed` OR `active`
2. AND booking has no assigned employee
3. System finds employee with **least bookings**
4. Assigns that employee to the booking

**Code (Backend):**
```java
// In BookingController.updateBookingStatus()
if (booking.getAssignedEmployee() == null && 
    (newStatus.equalsIgnoreCase("confirmed") || newStatus.equalsIgnoreCase("active"))) {
    employeeAssignmentService.assignEmployeeToBooking(booking);
}
```

**Example:**
```
Employee A: 5 bookings
Employee B: 3 bookings
Employee C: 2 bookings

New booking status → "confirmed"
System assigns to Employee C (least bookings)
```

---

## 📱 Frontend Implementation

### Employee Booking Details Screen

**File:** `employee_booking_details_screen.dart`

**Status Update Methods:**
```dart
Future<void> _updateStatus(String newStatus) async {
  final result = await _apiService.updateBookingStatus(
    widget.bookingId, 
    newStatus
  );
  if (result['success'] == true) {
    await _loadBookingDetails(); // Reload booking
    // Show success message
  }
}

void _checkIn() {
  _updateStatus('confirmed');
}

void _checkOut() {
  _updateStatus('completed');
}
```

**UI Buttons:**
- **"Check In"** → Calls `_checkIn()` → Status becomes `confirmed`
- **"Check Out"** → Calls `_checkOut()` → Status becomes `completed`
- **"Update Status"** → Opens dropdown → User selects status → Calls `_updateStatus()`

### API Service Method

**File:** `api_service.dart`

```dart
Future<Map<String, dynamic>> updateBookingStatus(int id, String status) async {
  final response = await http.patch(
    Uri.parse('$baseUrl/bookings/$id/status'),
    headers: await _getHeaders(), // Includes JWT token
    body: jsonEncode({'status': status}),
  );

  if (response.statusCode == 200) {
    return {'success': true, 'data': jsonDecode(response.body)};
  } else {
    return {'success': false, 'error': ...};
  }
}
```

---

## 🔐 Security & Permissions

### Employee Permissions

✅ **Can:**
- View assigned bookings only
- Update status of assigned bookings
- See customer and car details

❌ **Cannot:**
- View other employees' bookings
- Update bookings not assigned to them
- View all bookings without filter

### Manager Permissions

✅ **Can:**
- View ALL bookings
- Update status of ANY booking
- Filter bookings by customer/employee/status
- Override employee assignments

❌ **Cannot:**
- Create bookings as customer (but can view all)

---

## 📊 Complete Example Flow

### Scenario: Customer Creates Booking → Employee Confirms

#### Step 1: Customer Creates Booking

**Customer Action:**
- Selects car
- Chooses dates
- Creates booking

**Database State:**
```sql
id: 1
status: pending
assigned_employee_id: NULL
customer_id: 5
```

#### Step 2: Employee Views Dashboard

**Employee Action:**
- Logs in as employee
- Sees assigned bookings (initially empty or shows pending bookings)

**API Call:**
```http
GET /api/bookings/employee?employeeId=2
```

**Response:**
```json
[
  {
    "id": 1,
    "status": "pending",
    "assignedEmployee": null
  }
]
```

#### Step 3: Employee Opens Booking Details

**Employee Action:**
- Taps booking card
- Booking details screen opens
- Sees booking information

#### Step 4: Employee Confirms Booking

**Employee Action:**
- Taps "Check In" button
- Or selects "confirmed" from status dropdown

**API Call:**
```http
PATCH /api/bookings/1/status
Authorization: Bearer {employee_token}
{
  "status": "confirmed"
}
```

**Backend Process:**
1. Updates status: `pending` → `confirmed`
2. Checks: `assignedEmployee == null` ✅
3. Checks: `status == "confirmed"` ✅
4. Finds employee with least bookings
5. Assigns employee to booking
6. Saves to database

**Database State After:**
```sql
id: 1
status: confirmed
assigned_employee_id: 2  ← Auto-assigned!
customer_id: 5
```

**Response:**
```json
{
  "id": 1,
  "status": "confirmed",
  "assignedEmployee": {
    "userId": 2,
    "user": {
      "name": "Mohammed Employee"
    }
  }
}
```

#### Step 5: Employee Sees Updated Status

**Frontend:**
- Booking details screen reloads
- Status badge shows "Confirmed" (blue)
- Assigned employee shows in details
- Success message: "Status updated successfully"

---

## 🎯 Status Change Scenarios

### Scenario 1: Pending → Confirmed

**Who:** Employee or Manager  
**Action:** Tap "Check In" or select "confirmed"  
**Result:**
- Status changes to `confirmed`
- Employee auto-assigned (if not already assigned)
- Booking appears in employee's assigned list

### Scenario 2: Confirmed → Active

**Who:** Employee or Manager  
**Action:** Select "active" from status dropdown  
**Result:**
- Status changes to `active`
- Car is now considered "rented"
- Customer has the car

### Scenario 3: Active → Completed

**Who:** Employee or Manager  
**Action:** Tap "Check Out" or select "completed"  
**Result:**
- Status changes to `completed`
- Rental period ended
- Car returned

### Scenario 4: Any Status → Cancelled

**Who:** Employee or Manager  
**Action:** Select "cancelled" from status dropdown  
**Result:**
- Status changes to `cancelled`
- Booking is cancelled
- Car becomes available again

---

## 🔍 Verification Steps

### After Status Change:

1. **Check Frontend:**
   - Status badge updated
   - Success message shown
   - Booking details refreshed

2. **Check Database:**
   ```sql
   SELECT id, status, assigned_employee_id, updated_at
   FROM bookings 
   WHERE id = {booking_id};
   ```

3. **Check API Response:**
   - Response includes updated status
   - Response includes assigned employee (if auto-assigned)

---

## 📝 Quick Reference

### Employee Actions

| Action | Button/Method | Status Change | Auto-Assign? |
|--------|---------------|---------------|--------------|
| Check In | "Check In" button | `pending` → `confirmed` | ✅ Yes |
| Check Out | "Check Out" button | `active` → `completed` | ❌ No |
| Update Status | Status dropdown | Any → Any | ✅ If confirmed/active |

### Manager Actions

| Action | Button/Method | Status Change | Auto-Assign? |
|--------|---------------|---------------|--------------|
| Check In | "Check In" button | `pending` → `confirmed` | ✅ Yes |
| Check Out | "Check Out" button | `active` → `completed` | ❌ No |
| Update Status | Status dropdown | Any → Any | ✅ If confirmed/active |

### API Endpoint

**Update Status:**
```http
PATCH /api/bookings/{id}/status
Authorization: Bearer {token}
Content-Type: application/json

{
  "status": "confirmed"
}
```

**Response:**
```json
{
  "id": 1,
  "status": "confirmed",
  "assignedEmployee": {...},
  ...
}
```

---

## ✅ Summary

**Employee Workflow:**
1. Login → View assigned bookings
2. Tap booking → See details
3. Update status → Status saved
4. Auto-assignment happens if status is `confirmed` or `active`

**Manager Workflow:**
1. Login → View ALL bookings
2. Filter bookings (optional)
3. Tap booking → See details
4. Update status → Status saved
5. Auto-assignment happens if status is `confirmed` or `active`

**Key Points:**
- ✅ Employees see only assigned bookings
- ✅ Managers see all bookings
- ✅ Both can update status
- ✅ Auto-assignment happens automatically
- ✅ Status changes saved to database immediately

---

**Your booking status management system is ready! 🚀**
