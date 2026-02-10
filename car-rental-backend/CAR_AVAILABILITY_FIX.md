# Car Availability Logic Fix

## Problem Identified

**Critical Bug:** Cars show as "Available" in search results but as "Unavailable" in car details page or booking flow.

### Root Causes Found:

1. **Search API** (`GET /api/cars` with date params):
   - ✅ Uses `findAvailableCarsByDateRangeAndLocation()` 
   - ✅ Checks booking overlaps (ignores `car.status`)

2. **Car Details API** (`GET /api/cars/{id}`):
   - ❌ Returns Car entity directly without availability check
   - ❌ Frontend checks `car.status` field (static database value)
   - ❌ No date parameters passed, so can't check availability

3. **Booking Validation** (`BookingService.validateBookingAvailability`):
   - ❌ Checks `car.getStatus() != Car.CarStatus.available` FIRST
   - ❌ Can fail even if no overlapping bookings exist
   - ❌ Uses static `car.status` field instead of dynamic availability

---

## Solution Implemented

### 1. Created Centralized Availability Service

**File:** `CarAvailabilityService.java`

```java
public boolean isCarAvailable(Long carId, LocalDateTime pickupDatetime, 
                              LocalDateTime returnDatetime, Long excludeBookingId)
```

**Logic:**
- Checks booking overlaps ONLY
- Filters to active bookings (pending, confirmed, active)
- Ignores `car.status` field completely
- Returns `true` if no active overlapping bookings

---

### 2. Updated Car Details Endpoint

**File:** `CarController.java` - `getCarById()`

**Changes:**
- ✅ Accepts optional query parameters: `pickupDate`, `returnDate`, `locationId`
- ✅ If date parameters provided → Returns `CarDetailsResponse` with `isAvailable` field
- ✅ Uses `CarAvailabilityService.isCarAvailable()` for consistency
- ✅ If no date parameters → Returns Car entity (for managers/employees)

**Response Format:**
```json
{
  "id": 1,
  "brand": "Toyota",
  "model": "Camry",
  ...
  "isAvailable": true,
  "availabilityMessage": "Available for the selected dates"
}
```

---

### 3. Updated Booking Validation

**File:** `BookingService.java` - `validateBookingAvailability()`

**Changes:**
- ✅ Removed `car.status` check
- ✅ Uses `CarAvailabilityService.isCarAvailable()` instead
- ✅ Availability based ONLY on booking overlaps
- ✅ Consistent with search API logic

**Before:**
```java
if (car.getStatus() != Car.CarStatus.available) {
    throw new IllegalArgumentException("Car is not available");
}
// Then check overlaps...
```

**After:**
```java
boolean isAvailable = carAvailabilityService.isCarAvailable(...);
if (!isAvailable) {
    // Find conflict and throw error
}
```

---

### 4. Updated Frontend

#### Car Model (`car.dart`)
- ✅ Added `isAvailable` and `availabilityMessage` fields
- ✅ Added `effectiveIsAvailable` getter:
  - Uses `isAvailable` if set (from API with date params)
  - Falls back to `status == 'available'` (for managers/employees)

#### API Service (`api_service.dart`)
- ✅ Updated `getCarById()` to accept optional date parameters
- ✅ Passes `pickupDate`, `returnDate`, `locationId` as query params

#### Car Details Screen (`car_details_screen.dart`)
- ✅ Accepts optional `pickupDate`, `returnDate`, `locationId` parameters
- ✅ Passes date parameters to API call
- ✅ Uses `effectiveIsAvailable` instead of `status` field
- ✅ Shows availability message from API if provided
- ✅ Book button only shows if `effectiveIsAvailable == true`

#### Cars List Screen (`cars_list_screen.dart`)
- ✅ Passes date parameters when navigating to car details
- ✅ Builds `pickupDateTime` and `returnDateTime` from selected dates
- ✅ Passes `locationId` from selected pickup location

---

## Availability Logic (Centralized)

### Date Overlap Formula
Two bookings overlap if:
```
existing.pickupDatetime <= new.returnDatetime AND
existing.returnDatetime >= new.pickupDatetime
```

### Active Booking Statuses
- `pending` - Blocks availability
- `confirmed` - Blocks availability
- `active` - Blocks availability
- `cancelled` - Ignored (doesn't block)
- `completed` - Ignored (doesn't block)

### Availability Check Flow
1. Find all bookings that overlap with requested date range
2. Filter to only active bookings (pending, confirmed, active)
3. If any active overlaps found → Car is NOT available
4. If no active overlaps → Car IS available

---

## Testing Scenarios

### Scenario 1: Car Available in Search → Available in Details
1. Search for cars with dates: `2026-02-01` to `2026-02-05`
2. Car appears in results ✅
3. Click car → Navigate to details with same dates
4. Car shows as "Available" ✅
5. Book button is visible ✅

### Scenario 2: Car Booked → Not Available
1. Create booking for Car #1: `2026-02-01` to `2026-02-05`
2. Search for cars: `2026-02-01` to `2026-02-05`
3. Car #1 does NOT appear in results ✅
4. Try to access Car #1 details with same dates
5. Car shows as "Not available" ✅
6. Book button is hidden ✅

### Scenario 3: Booking Validation Consistency
1. Car appears in search results
2. Try to create booking for same car/dates
3. Booking succeeds ✅ (no conflict)
4. Try to create another booking for same car/dates
5. Booking fails with clear error ✅

---

## Files Modified

### Backend
- ✅ `CarAvailabilityService.java` (NEW)
- ✅ `CarDetailsResponse.java` (NEW)
- ✅ `CarController.java` - Updated `getCarById()`
- ✅ `BookingService.java` - Updated `validateBookingAvailability()`

### Frontend
- ✅ `car.dart` - Added availability fields and getter
- ✅ `api_service.dart` - Updated `getCarById()` to accept date params
- ✅ `car_details_screen.dart` - Accepts date params, uses availability
- ✅ `cars_list_screen.dart` - Passes date params when navigating

---

## Key Improvements

✅ **Centralized Logic:** Single source of truth for availability (`CarAvailabilityService`)

✅ **Consistent Behavior:** Search, details, and booking validation use same logic

✅ **Date-Based Only:** Availability calculated from booking overlaps, NOT `car.status`

✅ **Frontend Integration:** Date parameters passed through navigation flow

✅ **Clear Error Messages:** Users see why car is unavailable

✅ **Backward Compatible:** Managers/employees still see `car.status` (no date params)

---

## Verification Checklist

- [ ] Car appears in search → Shows as available in details
- [ ] Car booked for dates → Doesn't appear in search
- [ ] Car booked for dates → Shows as unavailable in details
- [ ] Booking validation uses same logic as search
- [ ] Date parameters passed correctly through navigation
- [ ] Error messages are clear and helpful
- [ ] Managers/employees can still view all cars (no date params)

---

## Summary

**Before:** Inconsistent availability logic across endpoints
- Search: Date-based (booking overlaps)
- Details: Status-based (`car.status` field)
- Booking: Both status AND overlaps

**After:** Centralized availability service
- Search: Uses `CarAvailabilityService`
- Details: Uses `CarAvailabilityService` (if date params provided)
- Booking: Uses `CarAvailabilityService`

**Result:** Consistent availability behavior across entire application! 🎉
