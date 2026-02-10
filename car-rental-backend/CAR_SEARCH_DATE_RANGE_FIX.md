# 🚗 Car Search Date Range Fix - Complete Explanation

## 📋 Problem Summary

**Issue:** Customers were searching for cars based on car status (`available`/`unavailable`), which caused incorrect results because:
- A car might be marked as `available` but already booked during the selected date range
- A car might be marked as `unavailable` but actually free for the selected dates

**Root Cause:** Car status is a static field that doesn't reflect actual booking availability for specific date ranges.

---

## ✅ Solution Overview

### New Behavior

**For Customers:**
- Search is based on **date range overlap**, NOT car status
- A car appears in results if and only if it has **NO overlapping bookings** for the selected dates
- Requires `pickupDate` and `returnDate` query parameters

**For Managers/Employees:**
- Still uses status-based filtering (existing behavior)
- Can filter by car status, type, search term
- No date range required

---

## 🔧 Implementation Details

### 1. **New Repository Method**

**File:** `CarRepository.java`

**Method:** `findAvailableCarsByDateRange()`

**JPQL Query:**
```sql
SELECT DISTINCT c FROM Car c WHERE 
  (:search IS NULL OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :search, '%')) OR 
   LOWER(c.model) LIKE LOWER(CONCAT('%', :search, '%')) OR 
   LOWER(c.plateNumber) LIKE LOWER(CONCAT('%', :search, '%'))) AND 
  (:type IS NULL OR c.type = :type) AND 
  NOT EXISTS (
    SELECT 1 FROM Booking b WHERE b.car.id = c.id AND 
    b.status IN ('pending', 'confirmed', 'active') AND 
    (b.pickupDatetime <= :returnDatetime AND b.returnDatetime >= :pickupDatetime)
  )
```

**Key Logic:**
- `NOT EXISTS`: Excludes cars that have any overlapping bookings
- `b.status IN ('pending', 'confirmed', 'active')`: Only considers active bookings
- `b.pickupDatetime <= :returnDatetime AND b.returnDatetime >= :pickupDatetime`: Overlap detection

### 2. **New Service Layer**

**File:** `CarService.java`

**Method:** `findAvailableCarsByDateRange()`

**Responsibilities:**
- Validates date parameters
- Ensures return date is after pickup date
- Delegates to repository for query execution

### 3. **Updated Controller**

**File:** `CarController.java`

**Logic:**
1. Extracts user role from JWT token (if present)
2. Determines if request is from customer:
   - No role OR role is `customer` AND
   - `pickupDate` and `returnDate` parameters provided
3. Routes to appropriate method:
   - **Customer:** `CarService.findAvailableCarsByDateRange()`
   - **Manager/Employee:** `CarService.findAllCars()` (status-based)

---

## 📅 Date Overlap Logic Explained

### Overlap Detection Formula

Two date ranges overlap if:
```
existing.pickupDatetime <= new.returnDatetime AND
existing.returnDatetime >= new.pickupDatetime
```

### Visual Examples

#### Example 1: Overlapping Bookings
```
Existing Booking: [Jan 25 ──────────── Jan 28]
New Search:       [Jan 26 ──────────── Jan 30]
                              ↑
                         OVERLAP!
Result: Car NOT available ❌
```

#### Example 2: No Overlap (Before)
```
Existing Booking: [Jan 25 ──────────── Jan 28]
New Search:       [Jan 20 ──────────── Jan 24]
Result: Car available ✅
```

#### Example 3: No Overlap (After)
```
Existing Booking: [Jan 25 ──────────── Jan 28]
New Search:       [Jan 29 ──────────── Feb 02]
Result: Car available ✅
```

#### Example 4: Complete Overlap
```
Existing Booking: [Jan 25 ──────────── Jan 28]
New Search:       [Jan 24 ──────────── Jan 30]
                         ↑              ↑
                    COMPLETE OVERLAP!
Result: Car NOT available ❌
```

#### Example 5: Adjacent Dates (No Overlap)
```
Existing Booking: [Jan 25 ──────────── Jan 28]
New Search:       [Jan 29 ──────────── Feb 02]
                    ↑
              Adjacent (no overlap)
Result: Car available ✅
```

### SQL Logic Breakdown

```sql
b.pickupDatetime <= :returnDatetime 
  -- Existing booking starts before or on new return date
  
AND 

b.returnDatetime >= :pickupDatetime
  -- Existing booking ends after or on new pickup date
```

**Why this works:**
- If existing booking starts after new return date → No overlap
- If existing booking ends before new pickup date → No overlap
- Otherwise → Overlap exists

---

## 🔍 Booking Status Filtering

### Blocking Statuses (Car NOT Available)
- ✅ `pending` - Booking created but not confirmed
- ✅ `confirmed` - Booking confirmed (payment made)
- ✅ `active` - Car currently rented

### Ignored Statuses (Car CAN Be Available)
- ❌ `cancelled` - Booking was cancelled
- ❌ `completed` - Booking completed, car returned

**Why:**
- Active bookings (pending, confirmed, active) block availability
- Completed/cancelled bookings don't block future availability

---

## 🧪 Example Scenarios

### Scenario 1: Customer Search with Available Car

**Request:**
```
GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00
```

**Database State:**
- Car #1: No bookings
- Car #2: Has booking (Jan 20-22, status: completed)
- Car #3: Has booking (Jan 30-Feb 2, status: confirmed)

**Result:**
- ✅ Car #1: Available (no bookings)
- ✅ Car #2: Available (booking completed, doesn't overlap)
- ❌ Car #3: NOT available (booking overlaps with search dates)

**Response:**
```json
[
  { "id": 1, "brand": "Toyota", "model": "Camry", ... },
  { "id": 2, "brand": "Honda", "model": "CR-V", ... }
]
```

### Scenario 2: Customer Search with Overlapping Booking

**Request:**
```
GET /api/cars?pickupDate=2026-01-26T10:00:00&returnDate=2026-01-30T10:00:00
```

**Database State:**
- Car #1: Has booking (Jan 25-28, status: pending)

**Result:**
- ❌ Car #1: NOT available (booking overlaps: Jan 25-28 overlaps with Jan 26-30)

**Response:**
```json
[]
```

### Scenario 3: Manager Search (Status-Based)

**Request:**
```
GET /api/cars?status=unavailable
Authorization: Bearer {manager_token}
```

**Result:**
- Returns all cars with status `unavailable` (regardless of bookings)
- Date parameters ignored

---

## 🔄 API Changes

### Customer Endpoint

**Before:**
```
GET /api/cars?status=available
```

**After:**
```
GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00
```

**Required Parameters:**
- `pickupDate`: ISO 8601 format (e.g., "2026-01-25T10:00:00")
- `returnDate`: ISO 8601 format (e.g., "2026-01-28T10:00:00")

**Optional Parameters:**
- `search`: Search term (brand, model, plate number)
- `type`: Car type (SUV, Sedan, etc.)

**Error Responses:**
```json
// Missing dates
{
  "error": "Invalid date format. Use ISO 8601 format (e.g., '2026-01-25T10:00:00')"
}

// Invalid date range
{
  "error": "Return date must be after pickup date"
}
```

### Manager/Employee Endpoint

**Unchanged:**
```
GET /api/cars?status=available&type=Sedan&search=Toyota
```

**Parameters:**
- `status`: Car status (available, unavailable, maintenance)
- `type`: Car type
- `search`: Search term

**No date parameters required.**

---

## 📊 Comparison: Old vs New

### Old Behavior (Status-Based)

```
Customer searches: GET /api/cars?status=available
↓
Backend: Returns all cars with status='available'
↓
Problem: Car might be available but already booked!
```

### New Behavior (Date Range-Based)

```
Customer searches: GET /api/cars?pickupDate=...&returnDate=...
↓
Backend: 
  1. Finds all cars
  2. Excludes cars with overlapping bookings (pending, confirmed, active)
  3. Returns only truly available cars
↓
Result: Car is available if and only if free for selected dates ✅
```

---

## 🎯 Benefits

### 1. **Accurate Availability**
- Shows only cars that are actually free for selected dates
- No false positives (cars marked available but booked)

### 2. **Prevents Double Booking**
- Date range validation at search level
- Combined with booking creation validation = double protection

### 3. **Better User Experience**
- Customers see only bookable cars
- No confusion about availability

### 4. **Role-Based Logic**
- Customers: Date range-based (accurate)
- Managers/Employees: Status-based (for inventory management)

---

## 🔐 Security & Validation

### Input Validation

1. **Date Format:**
   - Must be ISO 8601 format
   - Parsed using `DateTimeFormatter.ISO_LOCAL_DATE_TIME`

2. **Date Range:**
   - Return date must be after pickup date
   - Both dates required for customer searches

3. **Role Detection:**
   - Extracts role from JWT token
   - Falls back to customer behavior if no token

### Error Handling

```java
// Invalid date format
catch (DateTimeParseException e) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "Invalid date format..."));
}

// Invalid date range
catch (IllegalArgumentException e) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", e.getMessage()));
}
```

---

## 📝 Files Changed

### New Files
1. ✅ `CarService.java` - Service layer for car business logic

### Modified Files
1. ✅ `CarRepository.java` - Added `findAvailableCarsByDateRange()` method
2. ✅ `CarController.java` - Updated to use date range for customers

---

## 🧪 Testing

### Test Case 1: Customer Search with Available Car
```bash
GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00

Expected: Returns cars with no overlapping bookings
```

### Test Case 2: Customer Search with Overlapping Booking
```bash
# Create booking: Car #1, Jan 25-28, status: pending
# Then search: GET /api/cars?pickupDate=2026-01-26T10:00:00&returnDate=2026-01-30T10:00:00

Expected: Car #1 NOT in results
```

### Test Case 3: Manager Search (Status-Based)
```bash
GET /api/cars?status=unavailable
Authorization: Bearer {manager_token}

Expected: Returns all cars with status='unavailable' (regardless of bookings)
```

### Test Case 4: Completed Booking Doesn't Block
```bash
# Create booking: Car #1, Jan 20-22, status: completed
# Then search: GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00

Expected: Car #1 in results (completed booking doesn't block)
```

---

## ✅ Summary

**Fixed Issues:**
1. ✅ Removed status-based filtering for customers
2. ✅ Implemented date range-based availability
3. ✅ Excludes cars with overlapping bookings (pending, confirmed, active)
4. ✅ Ignores cancelled/completed bookings
5. ✅ Maintains status-based filtering for managers/employees

**Key Features:**
- Accurate availability based on actual bookings
- Prevents double booking at search level
- Role-based logic (customers vs managers/employees)
- Clean service layer implementation

**The car search now accurately reflects availability based on date ranges! 🚀**
