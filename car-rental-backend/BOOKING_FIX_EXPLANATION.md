# Booking Creation Fix - car_id Cannot Be Null

## Problem

When creating a booking from Flutter, the error occurred:
```
Column 'car_id' cannot be null
```

## Root Cause

1. **Flutter sends:** `carId` as a number (e.g., `"carId": 1`)
2. **Spring Boot expects:** A `Car` entity object (ManyToOne relationship)
3. **Issue:** The controller was trying to deserialize JSON directly into a `Booking` entity, but Jackson cannot automatically convert `carId` to a `Car` object

## Solution

### 1. Created BookingRequest DTO
**File:** `src/main/java/com/carrental/dto/BookingRequest.java`

This DTO accepts IDs (Long) instead of entity objects:
- `customerId` (Long)
- `carId` (Long) ← **This was missing!**
- `pickupLocationId` (Long)
- `dropoffLocationId` (Long)
- etc.

### 2. Updated BookingController
**File:** `src/main/java/com/carrental/controller/BookingController.java`

The `createBooking` method now:
1. Accepts `BookingRequest` (with IDs) instead of `Booking` entity
2. **Loads the Car entity** from `carId`:
   ```java
   Optional<Car> carOpt = carRepository.findById(request.getCarId());
   Car car = carOpt.get();
   booking.setCar(car); // Sets the Car entity, not just the ID
   ```
3. **Loads the Customer entity** from `customerId`
4. **Loads Location entities** if IDs are provided
5. **Loads Employee entity** if assignedEmployeeId is provided
6. Creates and saves the Booking with proper entity relationships

## What Changed

### Before (Broken):
```java
@PostMapping
public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
    // Jackson tries to deserialize JSON directly to Booking
    // But carId (number) cannot become Car (object) automatically
    Booking saved = bookingRepository.save(booking); // ❌ car is null
}
```

### After (Fixed):
```java
@PostMapping
public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
    // Load Car entity from carId
    Car car = carRepository.findById(request.getCarId()).get();
    
    // Create Booking and set the Car entity
    Booking booking = new Booking();
    booking.setCar(car); // ✅ Car entity is properly set
    // ... set other fields
    
    Booking saved = bookingRepository.save(booking); // ✅ Works!
}
```

## Flutter Side (No Changes Needed)

The Flutter app was already sending the correct data:
```dart
Map<String, dynamic> toJson() {
  return {
    'carId': carId,  // ✅ This is correct
    'customerId': customerId,
    // ... other fields
  };
}
```

The `BookingRequest` DTO matches the Flutter JSON structure perfectly.

## Testing

### Test Request (from Flutter):
```json
{
  "customerId": 1,
  "carId": 2,
  "pickupLocationId": 1,
  "dropoffLocationId": 1,
  "pickupLocationText": "Main Branch",
  "dropoffLocationText": "Main Branch",
  "pickupDatetime": "2026-01-25T10:00:00",
  "returnDatetime": "2026-01-27T10:00:00",
  "totalDays": 2,
  "totalPrice": 100.00,
  "status": "pending"
}
```

### Expected Result:
- ✅ Booking created successfully
- ✅ `car_id` is set correctly in database
- ✅ `customer_id` is set correctly
- ✅ All relationships are properly established

## Files Modified

1. ✅ **Created:** `src/main/java/com/carrental/dto/BookingRequest.java`
2. ✅ **Updated:** `src/main/java/com/carrental/controller/BookingController.java`
   - Changed `@RequestBody Booking` to `@RequestBody BookingRequest`
   - Added logic to load entities from IDs
   - Added validation for required fields
   - Added proper error handling

## Verification

After the fix, test booking creation:

1. **Start backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Create booking from Flutter app:**
   - Select a car
   - Fill in booking details
   - Submit booking
   - ✅ Should succeed without "car_id cannot be null" error

3. **Verify in database:**
   ```sql
   SELECT id, customer_id, car_id, status, total_price 
   FROM bookings 
   ORDER BY created_at DESC 
   LIMIT 1;
   ```
   - ✅ `car_id` should have a valid value (not NULL)
   - ✅ `customer_id` should have a valid value

## Summary

The fix ensures that:
- ✅ Flutter sends `carId` as a number (unchanged)
- ✅ Backend receives `carId` in `BookingRequest` DTO
- ✅ Backend loads the `Car` entity from the ID
- ✅ Backend sets the `Car` entity on the `Booking`
- ✅ Booking is saved with proper `car_id` foreign key

**The booking creation should now work correctly!** 🎉
