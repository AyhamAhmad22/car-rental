# Manager Employee Bookings Fix

## Problem

When logged in as **MANAGER**, the "Employee Bookings" page showed:
- "No bookings assigned"
- Empty list

**Root Cause:**
- The endpoint `/api/bookings/employee` only allowed employees
- Managers were rejected with 403 error: "User is not an employee"
- Managers need to see ALL bookings with assigned employees, not just their own

## Solution

Modified the endpoint to handle both **MANAGER** and **EMPLOYEE** roles:

### For MANAGER:
- ✅ Returns **ALL bookings** with assigned employees
- ✅ No filtering by manager ID
- ✅ Shows all employee assignments across the system

### For EMPLOYEE:
- ✅ Returns only bookings assigned to that specific employee
- ✅ Maintains existing security (employees only see their own bookings)

## Implementation

### Backend Changes

**File:** `src/main/java/com/carrental/controller/BookingController.java`

**Modified Method:** `getEmployeeBookings()`

**Changes:**
1. Removed strict employee-only check
2. Added role-based logic:
   - **Manager** → Get all bookings with `assignedEmployee != null`
   - **Employee** → Get bookings assigned to their `userId`
   - **Other roles** → Return 403 error

**Code:**
```java
@GetMapping("/employee")
public ResponseEntity<?> getEmployeeBookings(HttpServletRequest request) {
    // ... token extraction ...
    
    User user = userOpt.get();
    List<Booking> bookings;
    
    if (user.getRole() == User.Role.manager) {
        // Manager: Return ALL bookings with assigned employees
        List<Booking> allBookings = bookingRepository.findAll();
        bookings = allBookings.stream()
            .filter(b -> b.getAssignedEmployee() != null)
            .collect(Collectors.toList());
    } else if (user.getRole() == User.Role.employee) {
        // Employee: Return only bookings assigned to this employee
        bookings = bookingRepository.findByAssignedEmployee_UserId(userId);
    } else {
        // Customer or other roles: Not allowed
        return ResponseEntity.status(403)
            .body(Map.of("error", "Access denied..."));
    }
    
    // Convert to DTOs and return
    return ResponseEntity.ok(responses);
}
```

## Behavior by Role

### Manager Access
- **Sees:** All bookings with assigned employees
- **Filtering:** Only bookings where `assigned_employee_id IS NOT NULL`
- **Use Case:** Oversight, monitoring, management

### Employee Access
- **Sees:** Only bookings assigned to them
- **Filtering:** `assigned_employee_id = employee.user_id`
- **Use Case:** Personal workload, assigned tasks

### Customer Access
- **Sees:** Nothing (403 error)
- **Reason:** Not authorized for employee bookings view

## Testing

### Test 1: Manager View
1. Login as manager (`ali@manager.com`)
2. Navigate to "Employee Bookings"
3. **Expected:** 
   - ✅ Shows all bookings with assigned employees
   - ✅ Can see bookings assigned to different employees
   - ✅ No "No bookings assigned" message (if bookings exist)

### Test 2: Employee View
1. Login as employee (`mohammed@employee.com`)
2. Navigate to "Employee Bookings"
3. **Expected:**
   - ✅ Shows only bookings assigned to mohammed
   - ✅ Does NOT show bookings assigned to other employees
   - ✅ Maintains existing behavior

### Test 3: Customer View
1. Login as customer
2. Try to access Employee Bookings (if accessible)
3. **Expected:**
   - ✅ 403 error or access denied
   - ✅ Security maintained

## Database Query Comparison

### Manager Query (Conceptual)
```sql
SELECT * FROM bookings 
WHERE assigned_employee_id IS NOT NULL;
```

### Employee Query (Conceptual)
```sql
SELECT * FROM bookings 
WHERE assigned_employee_id = [EMPLOYEE_USER_ID];
```

## API Response

### Manager Response
```json
[
  {
    "id": 1,
    "customer": {...},
    "car": {...},
    "assignedEmployee": {
      "userId": 5,
      "user": {
        "name": "Mohammed",
        "email": "mohammed@employee.com"
      }
    },
    "status": "confirmed",
    ...
  },
  {
    "id": 2,
    "assignedEmployee": {
      "userId": 6,
      "user": {
        "name": "Fatima",
        "email": "fatima@employee.com"
      }
    },
    ...
  }
]
```

### Employee Response
```json
[
  {
    "id": 1,
    "assignedEmployee": {
      "userId": 5,  // Only this employee's bookings
      ...
    },
    ...
  }
]
```

## Security Considerations

✅ **Role-based access control** - Only managers and employees can access  
✅ **Data isolation for employees** - Employees only see their own bookings  
✅ **Manager oversight** - Managers can see all assignments  
✅ **JWT token validation** - User ID extracted from secure token  
✅ **No customer access** - Customers cannot view employee bookings  

## Summary

✅ **Manager can now see all employee bookings**  
✅ **Employee still sees only their own bookings**  
✅ **Security maintained with role-based filtering**  
✅ **No frontend changes needed** - Same endpoint, different behavior by role  

**The issue is now fixed!** 🎉
