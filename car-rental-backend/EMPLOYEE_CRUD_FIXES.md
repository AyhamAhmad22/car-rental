# Employee CRUD Fixes - Backend Issues Resolved

## Overview

Fixed two critical backend issues in employee management:
1. ✅ **Delete Employee Error** - Foreign key constraint failure
2. ✅ **Add Employee Error** - Null identifier issue

---

## Issue 1: Delete Employee Error

### Problem
```
Cannot delete or update a parent row: a foreign key constraint fails 
(bookings.assigned_employee_id references employees.user_id)
```

**Root Cause:**
- Bookings table has `assigned_employee_id` foreign key referencing `employees.user_id`
- MySQL prevents deletion of employee if bookings reference it
- Previous code didn't handle this constraint

### Solution Implemented

**Strategy:** **Reassign bookings to another employee** (best practice)

**Implementation:**
1. Check if employee has assigned bookings
2. If yes:
   - Find all other employees (excluding the one being deleted)
   - Select employee with least bookings (load balancing)
   - Reassign all bookings to that employee
   - Then delete the employee
3. If no bookings: Delete directly
4. If no other employees exist: Return error (prevent deletion)

**Code Changes:**
```java
@DeleteMapping("/employees/{id}")
@Transactional
public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
    // ... validation ...
    
    // Check for assigned bookings
    List<Booking> assignedBookings = bookingRepository.findByAssignedEmployee_UserId(id);
    
    if (!assignedBookings.isEmpty()) {
        // Get other employees (excluding deleted one)
        List<Employee> otherEmployees = allEmployees.stream()
            .filter(e -> !e.getUserId().equals(id))
            .toList();
        
        if (otherEmployees.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Cannot delete: No other employees to reassign bookings"));
        }
        
        // Find employee with least bookings
        Employee targetEmployee = findEmployeeWithLeastBookings(otherEmployees);
        
        // Reassign all bookings
        for (Booking booking : assignedBookings) {
            booking.setAssignedEmployee(targetEmployee);
            bookingRepository.save(booking);
        }
    }
    
    // Now safe to delete
    employeeRepository.delete(employee);
    userRepository.delete(user);
}
```

**Benefits:**
- ✅ No data loss (bookings preserved)
- ✅ Load balancing (least-bookings strategy)
- ✅ Transaction safety (@Transactional)
- ✅ Clear error messages

---

## Issue 2: Add Employee Error

### Problem
```
Failed to create employee: null identifier (com.carrental.entity.Employee)
```

**Root Cause:**
- `Employee` entity uses `@MapsId` annotation
- `@MapsId` means `userId` is derived from `user.getId()`
- Code was manually setting both `userId` and `user`, causing conflict
- Missing `@Transactional` could cause partial saves

### Solution Implemented

**Fix:**
1. Added `@Transactional` to ensure atomic operation
2. Removed manual `setUserId()` call
3. Only set `user` field - JPA automatically sets `userId` via `@MapsId`

**Code Changes:**
```java
@PostMapping("/employees")
@Transactional  // ✅ Added for transaction safety
public ResponseEntity<?> createEmployee(@RequestBody EmployeeRequest request) {
    // ... validation ...
    
    // Save user first to get generated ID
    User savedUser = userRepository.save(user);
    
    // Create Employee entity
    Employee employee = new Employee();
    employee.setUser(savedUser); // ✅ Only set user - @MapsId handles userId
    // ❌ REMOVED: employee.setUserId(savedUser.getId()); // Don't set manually!
    employee.setJobTitle(...);
    employee.setHireDate(...);
    
    // Save employee
    employeeRepository.save(employee);
}
```

**How @MapsId Works:**
- `@MapsId` tells JPA to use `user.getId()` as the primary key
- When you set `employee.setUser(savedUser)`, JPA automatically:
  1. Extracts `savedUser.getId()`
  2. Sets `employee.userId = savedUser.getId()`
  3. Uses it as the primary key

**Benefits:**
- ✅ Correct JPA usage
- ✅ Transaction safety
- ✅ No null identifier errors
- ✅ Proper entity relationship

---

## Technical Details

### Employee Entity Structure
```java
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @Column(name = "user_id")
    private Long userId;  // Primary key
    
    @OneToOne
    @JoinColumn(name = "user_id")
    @MapsId  // ✅ This makes userId = user.getId()
    private User user;
    
    // ... other fields ...
}
```

**Key Points:**
- `@MapsId` means `userId` is derived from `user.getId()`
- Don't manually set `userId` when using `@MapsId`
- Always set `user` first, then JPA handles `userId`

### Booking-Employee Relationship
```java
// In Booking entity
@ManyToOne
@JoinColumn(name = "assigned_employee_id")
private Employee assignedEmployee;  // Can be NULL
```

**Foreign Key:**
```sql
FOREIGN KEY (assigned_employee_id) REFERENCES employees(user_id)
```

---

## Testing

### Test 1: Create Employee
1. POST `/api/users/employees` with valid data
2. **Expected:** Employee created successfully
3. **Verify:** Check `users` and `employees` tables

### Test 2: Delete Employee (No Bookings)
1. Create employee
2. DELETE `/api/users/employees/{id}`
3. **Expected:** Employee deleted successfully

### Test 3: Delete Employee (With Bookings)
1. Create employee
2. Assign bookings to employee
3. DELETE `/api/users/employees/{id}`
4. **Expected:** 
   - Bookings reassigned to another employee
   - Employee deleted successfully
   - Response message shows reassignment count

### Test 4: Delete Last Employee (With Bookings)
1. Only one employee exists
2. Employee has assigned bookings
3. DELETE `/api/users/employees/{id}`
4. **Expected:** Error message preventing deletion

---

## Files Modified

1. ✅ **UserController.java**
   - Added `@Transactional` to `createEmployee()`
   - Fixed `@MapsId` usage (removed manual `setUserId()`)
   - Added `@Transactional` to `deleteEmployee()`
   - Added booking reassignment logic
   - Added `findEmployeeWithLeastBookings()` helper method
   - Injected `BookingRepository` and `EmployeeAssignmentService`

---

## Summary

✅ **Issue 1 Fixed:** Delete employee now safely reassigns bookings  
✅ **Issue 2 Fixed:** Create employee now works with proper `@MapsId` usage  
✅ **Transaction Safety:** Both operations use `@Transactional`  
✅ **Error Handling:** Clear error messages for edge cases  
✅ **Best Practices:** Load balancing for booking reassignment  

**Both issues are now resolved!** 🎉
