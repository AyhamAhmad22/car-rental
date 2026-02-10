# 📅 Date Overlap Logic - Detailed Explanation

## 🎯 Overview

The date overlap logic determines if a car is available for a given date range by checking if any existing bookings overlap with the requested dates.

---

## 📐 Overlap Detection Formula

### Mathematical Definition

Two date ranges overlap if:
```
Range 1: [start1, end1]
Range 2: [start2, end2]

Overlap exists if:
start1 <= end2 AND end1 >= start2
```

### In Our Context

```
Existing Booking: [pickupDatetime, returnDatetime]
New Search:       [newPickupDatetime, newReturnDatetime]

Overlap exists if:
pickupDatetime <= newReturnDatetime AND
returnDatetime >= newPickupDatetime
```

---

## 🔍 Visual Examples

### Example 1: Overlap (Partial)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 26 ──────────── Jan 30]
                ↑
          Overlap detected!
Result: NOT available ❌
```

**Why:** 
- `Jan 25 <= Jan 30` ✅ (pickupDatetime <= newReturnDatetime)
- `Jan 28 >= Jan 26` ✅ (returnDatetime >= newPickupDatetime)
- **Both conditions true → Overlap exists**

### Example 2: No Overlap (Before)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 20 ──────────── Jan 24]
Result: Available ✅
```

**Why:**
- `Jan 25 <= Jan 24` ❌ (pickupDatetime <= newReturnDatetime)
- **First condition false → No overlap**

### Example 3: No Overlap (After)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 29 ──────────── Feb 02]
Result: Available ✅
```

**Why:**
- `Jan 25 <= Feb 02` ✅ (pickupDatetime <= newReturnDatetime)
- `Jan 28 >= Jan 29` ❌ (returnDatetime >= newPickupDatetime)
- **Second condition false → No overlap**

### Example 4: Complete Overlap (New Contains Existing)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 24 ──────────── Jan 30]
                ↑              ↑
          Complete overlap!
Result: NOT available ❌
```

**Why:**
- `Jan 25 <= Jan 30` ✅
- `Jan 28 >= Jan 24` ✅
- **Both conditions true → Overlap exists**

### Example 5: Complete Overlap (Existing Contains New)
```
Existing: [Jan 24 ──────────── Jan 30]
New:      [Jan 25 ──────────── Jan 28]
                ↑              ↑
          Complete overlap!
Result: NOT available ❌
```

**Why:**
- `Jan 24 <= Jan 28` ✅
- `Jan 30 >= Jan 25` ✅
- **Both conditions true → Overlap exists**

### Example 6: Adjacent Dates (No Overlap)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 29 ──────────── Feb 02]
          ↑
    Adjacent (no overlap)
Result: Available ✅
```

**Why:**
- `Jan 25 <= Feb 02` ✅
- `Jan 28 >= Jan 29` ❌ (Jan 28 is before Jan 29)
- **Second condition false → No overlap**

### Example 7: Same Start Date (Overlap)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 25 ──────────── Jan 30]
          ↑
    Same start date
Result: NOT available ❌
```

**Why:**
- `Jan 25 <= Jan 30` ✅
- `Jan 28 >= Jan 25` ✅
- **Both conditions true → Overlap exists**

### Example 8: Same End Date (Overlap)
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 20 ──────────── Jan 28]
                              ↑
                        Same end date
Result: NOT available ❌
```

**Why:**
- `Jan 25 <= Jan 28` ✅
- `Jan 28 >= Jan 20` ✅
- **Both conditions true → Overlap exists**

---

## 💻 SQL/JPQL Implementation

### Query Logic

```sql
NOT EXISTS (
  SELECT 1 FROM Booking b WHERE 
  b.car.id = c.id AND 
  b.status IN ('pending', 'confirmed', 'active') AND 
  (b.pickupDatetime <= :returnDatetime AND b.returnDatetime >= :pickupDatetime)
)
```

### Breakdown

1. **`NOT EXISTS`**: Returns cars that DON'T have matching bookings
2. **`b.car.id = c.id`**: Matches bookings for the current car
3. **`b.status IN ('pending', 'confirmed', 'active')`**: Only considers active bookings
4. **`b.pickupDatetime <= :returnDatetime`**: Existing booking starts before/on new return
5. **`b.returnDatetime >= :pickupDatetime`**: Existing booking ends after/on new pickup

### Why This Works

The overlap condition is:
```
existing.pickupDatetime <= new.returnDatetime AND
existing.returnDatetime >= new.pickupDatetime
```

**If both are true:** Overlap exists → Car NOT available
**If either is false:** No overlap → Car available

---

## 🧮 Edge Cases Handled

### 1. **Exact Match**
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 25 ──────────── Jan 28]
Result: NOT available ❌ (overlap)
```

### 2. **Touching Dates**
```
Existing: [Jan 25 ──────────── Jan 28]
New:      [Jan 29 ──────────── Feb 02]
Result: Available ✅ (no overlap, adjacent)
```

### 3. **Zero-Duration Booking**
```
Existing: [Jan 25 ──────────── Jan 25] (same day)
New:      [Jan 25 ──────────── Jan 28]
Result: NOT available ❌ (overlap)
```

### 4. **Multiple Bookings**
```
Existing Booking 1: [Jan 20 ──────────── Jan 22] (completed)
Existing Booking 2: [Jan 25 ──────────── Jan 28] (pending)
New:                [Jan 26 ──────────── Jan 30]
Result: NOT available ❌ (Booking 2 overlaps)
```

---

## 📊 Truth Table

| Existing Start | Existing End | New Start | New End | Overlap? |
|---------------|-------------|-----------|---------|----------|
| Jan 25        | Jan 28      | Jan 26    | Jan 30  | ✅ Yes   |
| Jan 25        | Jan 28      | Jan 20    | Jan 24  | ❌ No    |
| Jan 25        | Jan 28      | Jan 29    | Feb 02  | ❌ No    |
| Jan 25        | Jan 28      | Jan 24    | Jan 30  | ✅ Yes   |
| Jan 25        | Jan 28      | Jan 25    | Jan 28  | ✅ Yes   |
| Jan 25        | Jan 28      | Jan 29    | Feb 02  | ❌ No    |

---

## ✅ Summary

**Overlap Detection:**
- Two date ranges overlap if they share any common time period
- Formula: `start1 <= end2 AND end1 >= start2`
- Implemented in SQL using `NOT EXISTS` with overlap condition

**Key Points:**
- Adjacent dates (touching) are NOT considered overlapping
- Same start/end dates ARE considered overlapping
- Zero-duration bookings (same day) ARE considered overlapping
- Only active bookings (pending, confirmed, active) block availability

**The logic ensures accurate availability checking based on actual booking dates! 🚀**
