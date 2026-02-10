# Lombok Setup Guide for IntelliJ IDEA

## Issue Fixed

**Problem:** Typo in `UserController.java` line 26
- ❌ `@RequiredArgsConstructory` (incorrect)
- ✅ `@RequiredArgsConstructor` (correct)

**Fix Applied:** Corrected the annotation name.

---

## If Lombok Still Doesn't Work in IntelliJ

### Option 1: Enable Lombok Plugin (Recommended)

1. **Install Lombok Plugin:**
   - File → Settings → Plugins
   - Search for "Lombok"
   - Install "Lombok" plugin
   - Restart IntelliJ

2. **Enable Annotation Processing:**
   - File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check: ✅ "Enable annotation processing"
   - Click OK

3. **Rebuild Project:**
   - Build → Rebuild Project

---

### Option 2: Use Explicit Constructor (Alternative)

If Lombok still doesn't work, here's the `UserController` with an explicit constructor:

```java
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final BookingRepository bookingRepository;
    private final EmployeeAssignmentService employeeAssignmentService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    // Explicit constructor for dependency injection
    public UserController(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            BookingRepository bookingRepository,
            EmployeeAssignmentService employeeAssignmentService,
            JwtUtil jwtUtil,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.bookingRepository = bookingRepository;
        this.employeeAssignmentService = employeeAssignmentService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }
    
    // ... rest of the methods remain the same
}
```

---

## Verify Lombok is Working

1. **Check if Lombok dependency is in pom.xml:**
   ```xml
   <dependency>
       <groupId>org.projectlombok</groupId>
       <artifactId>lombok</artifactId>
       <optional>true</optional>
   </dependency>
   ```
   ✅ Already present in your pom.xml

2. **Check if IntelliJ recognizes Lombok:**
   - Hover over `@RequiredArgsConstructor`
   - Should show Lombok annotation documentation
   - If it shows "Cannot resolve symbol", install the plugin

3. **Rebuild project:**
   - Build → Rebuild Project
   - Check if errors disappear

---

## Quick Fix Applied

**File:** `UserController.java`
**Line 26:** Fixed typo from `@RequiredArgsConstructory` to `@RequiredArgsConstructor`

The controller should now compile correctly! ✅
