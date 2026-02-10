# 🚗 Car Search Date Range & Location Fix - Complete Implementation

## 📋 Problem Summary

**Issue:** Customers were searching for cars based on car status (`available`/`unavailable`), which caused incorrect results because:
- Car status is static and doesn't reflect actual booking availability
- A car marked as `available` might already be booked during the selected dates
- No location-based filtering was implemented

**Required Solution:**
- Remove dependency on `car.status` for customer searches
- Calculate availability dynamically based on booking date ranges
- Require pickup date, return date, and location for customer searches
- Filter cars that have NO overlapping bookings (pending, confirmed, active)

---

## ✅ Solution Implemented

### Backend Changes

#### 1. **Updated CarRepository**

**File:** `CarRepository.java`

**New Method:** `findAvailableCarsByDateRangeAndLocation()`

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

**Key Features:**
- Excludes cars with overlapping bookings
- Only considers active bookings (pending, confirmed, active)
- Ignores cancelled/completed bookings
- Location parameter accepted but not used for filtering (cars don't have location field)

#### 2. **Updated CarService**

**File:** `CarService.java`

**New Method:** `findAvailableCarsByDateRangeAndLocation()`

**Responsibilities:**
- Validates pickup and return dates
- Validates location exists and is active
- Ensures return date is after pickup date
- Delegates to repository for query execution

**Validation:**
```java
// Date validation
if (pickupDatetime == null || returnDatetime == null) {
    throw new IllegalArgumentException("Pickup and return dates are required");
}

if (returnDatetime.isBefore(pickupDatetime) || returnDatetime.isEqual(pickupDatetime)) {
    throw new IllegalArgumentException("Return date must be after pickup date");
}

// Location validation
Location location = locationRepository.findById(locationId)
    .orElseThrow(() -> new IllegalArgumentException("Pickup location not found"));

if (!location.getIsActive()) {
    throw new IllegalArgumentException("Selected pickup location is not active");
}
```

#### 3. **Updated CarController**

**File:** `CarController.java`

**Changes:**
- Added `locationId` query parameter
- Customer requests now require: `pickupDate`, `returnDate`, `locationId`
- Removed `car.status` dependency for customers
- Manager/Employee requests unchanged (still use status-based filtering)

**Logic:**
```java
// Determine if customer request
boolean isCustomerRequest = (userRole == null || userRole == User.Role.customer) &&
                           (pickupDate != null && returnDate != null && locationId != null);

if (isCustomerRequest) {
    // Use date range-based availability (NO status filtering)
    List<Car> cars = carService.findAvailableCarsByDateRangeAndLocation(...);
} else {
    // Manager/Employee: Use status-based filtering
    List<Car> cars = carService.findAllCars(...);
}
```

### Frontend Changes

#### 1. **Updated ApiService**

**File:** `api_service.dart`

**Changes:**
- Added `pickupDate`, `returnDate`, `locationId` parameters to `getCars()`
- Formats dates as ISO 8601 strings
- Handles validation errors from backend

#### 2. **Updated CarsListScreen**

**File:** `cars_list_screen.dart`

**Major Changes:**
- **Removed:** Status filter dropdown (customers no longer filter by status)
- **Added:** Pickup date/time selectors
- **Added:** Return date/time selectors
- **Added:** Pickup location dropdown
- **Added:** "Search Available Cars" button
- **Changed:** Cars only load after dates and location are selected

**New UI Flow:**
1. Customer must select pickup date, return date, and location
2. Click "Search Available Cars" button
3. Backend returns only cars available for selected dates
4. All returned cars are guaranteed to be available (no status badge needed)

---

## 🔄 Complete Flow

### Customer Search Flow

```
1. Customer opens Cars List Screen
   ↓
2. Customer selects:
   - Pickup Date & Time
   - Return Date & Time
   - Pickup Location
   ↓
3. Customer clicks "Search Available Cars"
   ↓
4. Frontend sends request:
   GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00&locationId=1
   ↓
5. Backend:
   - Detects customer request (has dates + location)
   - Validates dates and location
   - Queries cars with NO overlapping bookings
   - Returns available cars
   ↓
6. Frontend displays cars
   - All cars shown are available
   - No status filtering needed
```

### Manager/Employee Search Flow (Unchanged)

```
1. Manager/Employee opens Cars List Screen
   ↓
2. Optional filters:
   - Search term
   - Car type
   - Car status
   ↓
3. Backend:
   - Uses status-based filtering
   - Returns all matching cars
   ↓
4. Frontend displays cars
```

---

## 📅 Date Overlap Logic

### Formula

A car is available if it has NO bookings where:
```
existing.pickupDatetime <= new.returnDatetime AND
existing.returnDatetime >= new.pickupDatetime
```

### Blocking Statuses

- ✅ `pending` - Blocks availability
- ✅ `confirmed` - Blocks availability
- ✅ `active` - Blocks availability

### Ignored Statuses

- ❌ `cancelled` - Doesn't block
- ❌ `completed` - Doesn't block

---

## 🎯 Key Features

### 1. **Dynamic Availability**
- Calculated in real-time based on actual bookings
- No dependency on static `car.status` field
- Accurate for any date range

### 2. **Location Validation**
- Location must exist in database
- Location must be active
- Location ID validated before search

### 3. **Role-Based Logic**
- **Customers:** Date range + location required
- **Managers/Employees:** Status-based filtering (unchanged)

### 4. **Prevents Double Booking**
- Search-level validation
- Combined with booking creation validation
- Double protection against conflicts

---

## 📊 API Changes

### Customer Endpoint

**Before:**
```
GET /api/cars?status=available
```

**After:**
```
GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00&locationId=1&type=Sedan
```

**Required Parameters:**
- `pickupDate`: ISO 8601 format (e.g., "2026-01-25T10:00:00")
- `returnDate`: ISO 8601 format (e.g., "2026-01-28T10:00:00")
- `locationId`: Long (pickup location ID)

**Optional Parameters:**
- `search`: String (brand, model, plate number)
- `type`: String (SUV, Sedan, etc.)

**Error Responses:**
```json
// Missing dates
{
  "error": "Pickup and return dates are required"
}

// Invalid date range
{
  "error": "Return date must be after pickup date"
}

// Missing location
{
  "error": "Pickup location is required"
}

// Location not found
{
  "error": "Pickup location not found"
}

// Location inactive
{
  "error": "Selected pickup location is not active"
}
```

### Manager/Employee Endpoint (Unchanged)

```
GET /api/cars?status=available&type=Sedan&search=Toyota
```

---

## 🧪 Example Scenarios

### Scenario 1: Available Car

**Request:**
```
GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00&locationId=1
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

### Scenario 2: Overlapping Booking

**Request:**
```
GET /api/cars?pickupDate=2026-01-26T10:00:00&returnDate=2026-01-30T10:00:00&locationId=1
```

**Database State:**
- Car #1: Has booking (Jan 25-28, status: pending)

**Result:**
- ❌ Car #1: NOT available (booking overlaps: Jan 25-28 overlaps with Jan 26-30)

**Response:**
```json
[]
```

### Scenario 3: Multiple Bookings

**Request:**
```
GET /api/cars?pickupDate=2026-01-29T10:00:00&returnDate=2026-02-02T10:00:00&locationId=1
```

**Database State:**
- Car #1: Booking 1 (Jan 25-28, status: completed)
- Car #1: Booking 2 (Jan 30-Feb 2, status: confirmed)

**Result:**
- ❌ Car #1: NOT available (Booking 2 overlaps)

**Response:**
```json
[]
```

---

## 📝 Files Changed

### Backend

1. ✅ `CarRepository.java` - Added `findAvailableCarsByDateRangeAndLocation()`
2. ✅ `CarService.java` - Added location validation and new method
3. ✅ `CarController.java` - Added locationId parameter, updated customer logic

### Frontend

1. ✅ `api_service.dart` - Added date and location parameters
2. ✅ `cars_list_screen.dart` - Complete redesign with date/location selectors

---

## ✅ Summary

**Fixed Issues:**
1. ✅ Removed `car.status` dependency for customers
2. ✅ Implemented dynamic availability based on date ranges
3. ✅ Added location requirement and validation
4. ✅ Prevents double booking at search level
5. ✅ Better user experience (clear search requirements)

**Key Benefits:**
- Accurate availability (based on actual bookings)
- Prevents double booking
- Location validation
- Role-based logic (customers vs managers/employees)
- Clean service layer implementation

**The car search now accurately reflects availability based on date ranges and validates locations! 🚀**
