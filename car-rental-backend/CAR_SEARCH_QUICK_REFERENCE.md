# 🚗 Car Search - Quick Reference

## ✅ What Changed

**For Customers:**
- ❌ Removed: Status-based filtering (`car.status` no longer used)
- ✅ Added: Date range-based availability (pickupDate, returnDate required)
- ✅ Added: Location requirement (locationId required)
- ✅ Result: Only cars with NO overlapping bookings are shown

**For Managers/Employees:**
- ✅ Unchanged: Still use status-based filtering

---

## 📋 Customer Search Requirements

### Required Parameters
1. **pickupDate** - ISO 8601 format (e.g., "2026-01-25T10:00:00")
2. **returnDate** - ISO 8601 format (e.g., "2026-01-28T10:00:00")
3. **locationId** - Pickup location ID

### Optional Parameters
- `search` - Search term (brand, model, plate number)
- `type` - Car type (SUV, Sedan, etc.)

---

## 🔍 Availability Logic

**A car is available if:**
- Has NO bookings with status: `pending`, `confirmed`, or `active`
- That overlap with the selected date range

**Date Overlap Formula:**
```
existing.pickupDatetime <= new.returnDatetime AND
existing.returnDatetime >= new.pickupDatetime
```

---

## 📝 Files Changed

### Backend
- `CarRepository.java` - New query method
- `CarService.java` - Location validation
- `CarController.java` - Role-based routing

### Frontend
- `api_service.dart` - Added date/location parameters
- `cars_list_screen.dart` - Complete UI redesign

---

## 🧪 Testing

### Test Case 1: Available Car
```
Request: GET /api/cars?pickupDate=2026-01-25T10:00:00&returnDate=2026-01-28T10:00:00&locationId=1
Expected: Returns cars with no overlapping bookings
```

### Test Case 2: Overlapping Booking
```
Database: Car #1 has booking (Jan 25-28, status: pending)
Request: GET /api/cars?pickupDate=2026-01-26T10:00:00&returnDate=2026-01-30T10:00:00&locationId=1
Expected: Car #1 NOT in results
```

---

**The system now accurately shows available cars based on date ranges! 🚀**
