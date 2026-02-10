# 🚗 Car Display Logic - How Cars Are Shown to Customers

## 🎯 Overview

This guide explains **what determines which cars are displayed** when customers browse the car list.

---

## 📊 Current Implementation

### Backend Behavior

**Endpoint:** `GET /api/cars`

**Default Behavior:**
- ✅ Returns **ALL cars** (no filtering by default)
- ✅ Includes cars with status: `available`, `unavailable`, `maintenance`
- ✅ No authentication required (public endpoint)

**Optional Filters:**
- `?search={term}` - Search by brand, model, or plate number
- `?type={type}` - Filter by car type (SUV, Sedan, etc.)
- `?status={status}` - Filter by status (available, unavailable, maintenance)

**Code (CarController.java):**
```java
@GetMapping
public ResponseEntity<List<Car>> getCars(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String status) {
    
    if (search != null || type != null || status != null) {
        // Use filtered search
        List<Car> cars = carRepository.searchCars(search, carType, carStatus);
        return ResponseEntity.ok(cars);
    }
    
    // Return ALL cars (no filter)
    return ResponseEntity.ok(carRepository.findAll());
}
```

### Frontend Behavior

**File:** `cars_list_screen.dart`

**Default Behavior:**
- ✅ Shows **ALL cars** from API
- ✅ Customer can filter by:
  - Search text (brand/model/plate)
  - Type dropdown (SUV, Sedan, etc.)
  - Status dropdown (available, unavailable, maintenance)

**Code:**
```dart
Future<void> _loadCars() async {
  final cars = await _apiService.getCars(
    type: _selectedType,    // Optional filter
    status: _selectedStatus, // Optional filter
  );
  // Shows all cars if no filters selected
}
```

---

## 🔍 What Determines Car Visibility

### 1. **Car Status** (Primary Condition)

**Car Status Values:**
- `available` - Car can be rented ✅
- `unavailable` - Car not available for rent ❌
- `maintenance` - Car under maintenance 🔧

**Current Behavior:**
- **By default:** ALL statuses are shown
- **With filter:** Customer can select specific status

**Example:**
```
Database has:
- Car 1: status = "available"
- Car 2: status = "unavailable"
- Car 3: status = "maintenance"

Default API call: GET /api/cars
Returns: All 3 cars

Filtered API call: GET /api/cars?status=available
Returns: Only Car 1
```

### 2. **Search Filter** (Optional)

**Searches in:**
- Car brand (e.g., "Toyota")
- Car model (e.g., "Camry")
- Plate number (e.g., "ABC-123")

**Example:**
```
Search: "Toyota"
Returns: All Toyota cars (regardless of status)
```

### 3. **Type Filter** (Optional)

**Car Types:**
- SUV
- Sedan
- Hatchback
- Coupe
- Van
- Pickup

**Example:**
```
Filter: type = "SUV"
Returns: All SUV cars (regardless of status)
```

---

## ⚠️ Current Issue

**Problem:**
- By default, customers see **ALL cars** including:
  - Unavailable cars ❌
  - Maintenance cars 🔧
  - Available cars ✅

**Expected Behavior (Typical):**
- Customers should see **only available cars** by default
- Unavailable/maintenance cars should be hidden

---

## ✅ Recommended Solution

### Option 1: Filter by Status in Frontend (Quick Fix)

**Update `cars_list_screen.dart`:**
```dart
Future<void> _loadCars() async {
  setState(() => _isLoading = true);
  try {
    // Default to showing only available cars
    final cars = await _apiService.getCars(
      type: _selectedType,
      status: _selectedStatus ?? 'available', // Default to 'available'
    );
    // ...
  }
}
```

**Result:**
- Customers see only `available` cars by default
- Can still filter to see all statuses if needed

### Option 2: Filter by Status in Backend (Better Solution)

**Update `CarController.java`:**
```java
@GetMapping
public ResponseEntity<List<Car>> getCars(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String status) {
    
    try {
        // Default to 'available' if no status specified
        Car.CarStatus carStatus = (status != null) 
            ? Car.CarStatus.valueOf(status) 
            : Car.CarStatus.available; // Default filter
        
        if (search != null || type != null || status != null) {
            Car.CarType carType = type != null ? Car.CarType.valueOf(type) : null;
            List<Car> cars = carRepository.searchCars(search, carType, carStatus);
            return ResponseEntity.ok(cars);
        }
        
        // Return only available cars by default
        return ResponseEntity.ok(carRepository.findByStatus(Car.CarStatus.available));
    } catch (Exception e) {
        return ResponseEntity.status(500).body(List.of());
    }
}
```

**Result:**
- API returns only `available` cars by default
- Managers/Employees can still see all cars by explicitly filtering

---

## 📋 Car Status Meanings

### `available` ✅
- **Meaning:** Car is ready to rent
- **Should Show:** ✅ Yes (default)
- **Can Book:** ✅ Yes
- **Use Case:** Customer can create booking

### `unavailable` ❌
- **Meaning:** Car is not available (sold, removed, etc.)
- **Should Show:** ❌ No (by default)
- **Can Book:** ❌ No
- **Use Case:** Car removed from fleet

### `maintenance` 🔧
- **Meaning:** Car is under maintenance/repair
- **Should Show:** ❌ No (by default)
- **Can Book:** ❌ No
- **Use Case:** Car being serviced

---

## 🔄 Complete Flow: Customer Views Cars

### Step 1: Customer Opens Car List

**Frontend Action:**
- Customer navigates to "Cars" screen
- Screen loads

**API Call:**
```http
GET /api/cars
```

**Current Response:**
```json
[
  {
    "id": 1,
    "brand": "Toyota",
    "model": "Camry",
    "status": "available",
    ...
  },
  {
    "id": 2,
    "brand": "Honda",
    "model": "CR-V",
    "status": "unavailable",  ← Should be hidden
    ...
  },
  {
    "id": 3,
    "brand": "BMW",
    "model": "X5",
    "status": "maintenance",  ← Should be hidden
    ...
  }
]
```

**Frontend Display:**
- Shows ALL 3 cars
- Customer can see unavailable/maintenance cars ❌

### Step 2: Customer Applies Filter (Optional)

**Frontend Action:**
- Customer selects "Available" from status dropdown

**API Call:**
```http
GET /api/cars?status=available
```

**Response:**
```json
[
  {
    "id": 1,
    "brand": "Toyota",
    "model": "Camry",
    "status": "available",
    ...
  }
]
```

**Frontend Display:**
- Shows only available cars ✅

---

## 🎯 Recommended Implementation

### Backend Change (Recommended)

**Update `CarController.getCars()` to default to available:**

```java
@GetMapping
public ResponseEntity<List<Car>> getCars(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String status) {
    
    try {
        Car.CarType carType = type != null ? Car.CarType.valueOf(type) : null;
        
        // Default to 'available' if no status specified
        Car.CarStatus carStatus = (status != null) 
            ? Car.CarStatus.valueOf(status) 
            : Car.CarStatus.available;
        
        if (search != null || type != null || status != null || true) {
            // Always use searchCars with default 'available' status
            List<Car> cars = carRepository.searchCars(search, carType, carStatus);
            return ResponseEntity.ok(cars);
        }
        
        // Fallback: return only available cars
        return ResponseEntity.ok(carRepository.findByStatus(Car.CarStatus.available));
    } catch (Exception e) {
        return ResponseEntity.status(500).body(List.of());
    }
}
```

**Result:**
- ✅ Customers see only `available` cars by default
- ✅ Managers/Employees can see all by using `?status=` filter
- ✅ Better user experience

---

## 📊 Database Query Logic

### Current Query (searchCars)

**SQL Equivalent:**
```sql
SELECT * FROM cars 
WHERE 
  (:search IS NULL OR 
   LOWER(brand) LIKE LOWER(CONCAT('%', :search, '%')) OR
   LOWER(model) LIKE LOWER(CONCAT('%', :search, '%')) OR
   LOWER(plate_number) LIKE LOWER(CONCAT('%', :search, '%')))
  AND (:type IS NULL OR type = :type)
  AND (:status IS NULL OR status = :status)
```

**With Default Status:**
```sql
SELECT * FROM cars 
WHERE 
  (:search IS NULL OR ...)
  AND (:type IS NULL OR type = :type)
  AND status = 'available'  -- Default filter
```

---

## 🔍 Verification

### Check What Customers See

**Test 1: Default View**
```http
GET /api/cars
```

**Expected (After Fix):**
- Only cars with `status = 'available'`

**Current (Before Fix):**
- All cars (available, unavailable, maintenance)

**Test 2: Explicit Filter**
```http
GET /api/cars?status=available
GET /api/cars?status=unavailable
GET /api/cars?status=maintenance
```

**Expected:**
- Returns cars matching the specified status

---

## 📝 Summary

### Current Behavior

| Condition | What Customers See |
|-----------|-------------------|
| **Default (no filter)** | ALL cars (available + unavailable + maintenance) |
| **Filter: status=available** | Only available cars |
| **Filter: status=unavailable** | Only unavailable cars |
| **Filter: status=maintenance** | Only maintenance cars |

### Recommended Behavior

| Condition | What Customers See |
|-----------|-------------------|
| **Default (no filter)** | Only available cars ✅ |
| **Filter: status=available** | Only available cars |
| **Filter: status=unavailable** | Only unavailable cars |
| **Filter: status=maintenance** | Only maintenance cars |
| **Filter: status=all** (new) | All cars (for managers) |

---

## 🎯 Key Points

1. **Car Status Determines Visibility:**
   - `available` → Should be shown ✅
   - `unavailable` → Should be hidden ❌
   - `maintenance` → Should be hidden ❌

2. **Current Issue:**
   - All cars shown by default (including unavailable/maintenance)

3. **Solution:**
   - Default to `status=available` in backend or frontend
   - Customers see only rentable cars
   - Managers can still see all cars with filters

4. **Filter Options:**
   - Search (brand/model/plate)
   - Type (SUV/Sedan/etc.)
   - Status (available/unavailable/maintenance)

---

**The car display is based on the `status` field in the database. Currently, all cars are shown by default, but it's recommended to filter to show only `available` cars! 🚗**
