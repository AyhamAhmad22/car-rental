# Payment Creation Fix - booking_id Cannot Be Null

## Problem

When creating a payment from Flutter, the error occurred:
```
Column 'booking_id' cannot be null
```

## Root Cause

1. **Flutter sends:** `bookingId` as a number (e.g., `"bookingId": 1`)
2. **Spring Boot expects:** A `Booking` entity object (OneToOne relationship)
3. **Issue:** The controller was trying to deserialize JSON directly into a `Payment` entity, but Jackson cannot automatically convert `bookingId` to a `Booking` object

## Solution

### 1. Created PaymentRequest DTO
**File:** `src/main/java/com/carrental/dto/PaymentRequest.java`

This DTO accepts IDs (Long) instead of entity objects:
- `bookingId` (Long) ← **This was missing!**
- `method` (String)
- `amount` (BigDecimal)
- `status` (String)
- `transactionRef` (String, optional)
- `paidAt` (LocalDateTime, optional)

### 2. Updated PaymentController
**File:** `src/main/java/com/carrental/controller/PaymentController.java`

The `createPayment` method now:
1. Accepts `PaymentRequest` (with bookingId) instead of `Payment` entity
2. **Loads the Booking entity** from `bookingId`:
   ```java
   Optional<Booking> bookingOpt = bookingRepository.findById(request.getBookingId());
   Booking booking = bookingOpt.get();
   payment.setBooking(booking); // Sets the Booking entity, not just the ID
   ```
3. **Checks if payment already exists** (OneToOne relationship - one payment per booking)
4. **Sets payment method and status** from request
5. Creates and saves the Payment with proper Booking relationship

### 3. Updated PaymentRepository
**File:** `src/main/java/com/carrental/repository/PaymentRepository.java`

Added method to check for existing payments:
```java
Optional<Payment> findByBooking(Booking booking);
```

## What Changed

### Before (Broken):
```java
@PostMapping
public ResponseEntity<?> createPayment(@RequestBody Payment payment) {
    // Jackson tries to deserialize JSON directly to Payment
    // But bookingId (number) cannot become Booking (object) automatically
    Payment saved = paymentRepository.save(payment); // ❌ booking is null
}
```

### After (Fixed):
```java
@PostMapping
public ResponseEntity<?> createPayment(@RequestBody PaymentRequest request) {
    // Load Booking entity from bookingId
    Booking booking = bookingRepository.findById(request.getBookingId()).get();
    
    // Create Payment and set the Booking entity
    Payment payment = new Payment();
    payment.setBooking(booking); // ✅ Booking entity is properly set
    // ... set other fields
    
    Payment saved = paymentRepository.save(payment); // ✅ Works!
}
```

## Flutter Side (No Changes Needed)

The Flutter app was already sending the correct data:
```dart
Map<String, dynamic> toJson() {
  return {
    'bookingId': bookingId,  // ✅ This is correct
    'method': method.name,
    'amount': amount,
    'status': status.name,
    // ... other fields
  };
}
```

The `PaymentRequest` DTO matches the Flutter JSON structure perfectly.

## Testing

### Test Request (from Flutter):
```json
{
  "bookingId": 1,
  "method": "wallet",
  "amount": 100.00,
  "status": "pending"
}
```

### Expected Result:
- ✅ Payment created successfully
- ✅ `booking_id` is set correctly in database
- ✅ Payment linked to booking via OneToOne relationship
- ✅ All payment fields saved correctly

## Files Modified

1. ✅ **Created:** `src/main/java/com/carrental/dto/PaymentRequest.java`
2. ✅ **Updated:** `src/main/java/com/carrental/controller/PaymentController.java`
   - Changed `@RequestBody Payment` to `@RequestBody PaymentRequest`
   - Added logic to load Booking entity from bookingId
   - Added validation for required fields
   - Added check for existing payment (OneToOne constraint)
   - Added proper error handling
3. ✅ **Updated:** `src/main/java/com/carrental/repository/PaymentRepository.java`
   - Added `findByBooking` method

## Verification

After the fix, test payment creation:

1. **Start backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Create booking from Flutter app:**
   - Select a car
   - Fill in booking details
   - Submit booking
   - ✅ Booking created successfully

3. **Pay for booking:**
   - Click "Pay Now" on Payment Screen
   - Select payment method (Wallet/Card/Cash)
   - Submit payment
   - ✅ Should succeed without "booking_id cannot be null" error

4. **Verify in database:**
   ```sql
   SELECT id, booking_id, method, amount, status 
   FROM payments 
   ORDER BY created_at DESC 
   LIMIT 1;
   ```
   - ✅ `booking_id` should have a valid value (not NULL)
   - ✅ Payment method and amount should be correct

## Important Notes

### OneToOne Relationship
- Each booking can have **only one payment**
- If you try to create a second payment for the same booking, you'll get an error
- This is enforced by the `unique = true` constraint on `booking_id`

### Payment Flow
1. Customer creates booking → Booking saved with status "pending"
2. Customer navigates to Payment Screen → Booking ID passed
3. Customer selects payment method → Payment created with booking_id
4. Payment status can be updated later (pending → paid)

## Summary

The fix ensures that:
- ✅ Flutter sends `bookingId` as a number (unchanged)
- ✅ Backend receives `bookingId` in `PaymentRequest` DTO
- ✅ Backend loads the `Booking` entity from the ID
- ✅ Backend sets the `Booking` entity on the `Payment`
- ✅ Payment is saved with proper `booking_id` foreign key
- ✅ OneToOne relationship is enforced (one payment per booking)

**The payment creation should now work correctly!** 🎉
