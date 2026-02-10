package com.carrental.controller;

import com.carrental.config.JwtUtil;
import com.carrental.dto.UserUpdateRequest;
import com.carrental.dto.EmployeeRequest;
import com.carrental.entity.User;
import com.carrental.entity.Employee;
import com.carrental.entity.Booking;
import com.carrental.repository.UserRepository;
import com.carrental.repository.EmployeeRepository;
import com.carrental.repository.BookingRepository;
import com.carrental.service.EmployeeAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final BookingRepository bookingRepository;
    private final EmployeeAssignmentService employeeAssignmentService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
            }

            String token = authHeader.substring(7); // Remove "Bearer " prefix
            Long userId = jwtUtil.extractUserId(token);

            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
            }

            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                return ResponseEntity.ok(userOpt.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid or expired token: " + e.getMessage()));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @RequestBody UserUpdateRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // Extract user ID from JWT token
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
            }

            // Load existing user from database
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User existingUser = userOpt.get();

            // Update only allowed fields (name, email, phone)
            // Preserve password_hash, role, isActive, createdAt
            if (request.getName() != null && !request.getName().trim().isEmpty()) {
                existingUser.setName(request.getName().trim());
            }

            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                // Check if email is already taken by another user
                Optional<User> emailUser = userRepository.findByEmail(request.getEmail().trim());
                if (emailUser.isPresent() && !emailUser.get().getId().equals(userId)) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email already in use"));
                }
                existingUser.setEmail(request.getEmail().trim());
            }

            // Phone can be null/empty
            if (request.getPhone() != null) {
                existingUser.setPhone(request.getPhone().trim().isEmpty() ? null : request.getPhone().trim());
            } else {
                existingUser.setPhone(null);
            }

            // password_hash, role, isActive, createdAt are preserved from existing user
            // No need to set them - they remain unchanged

            // Save updated user
            User updated = userRepository.save(existingUser);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", "Failed to update profile: " + e.getMessage()));
        }
    }

    @GetMapping("/employees")
    public ResponseEntity<?> getEmployees() {
        try {
            List<User> employees = userRepository.findByRole(User.Role.employee);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    @PostMapping("/employees")
    @Transactional
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeRequest request) {
        try {
            // Validate required fields
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Name is required"));
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email is required"));
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Password is required"));
            }

            // Check if email already exists
            if (userRepository.existsByEmail(request.getEmail().trim())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already exists"));
            }

            // Create User entity
            User user = new User();
            user.setName(request.getName().trim());
            user.setEmail(request.getEmail().trim());
            user.setPhone(request.getPhone() != null && !request.getPhone().trim().isEmpty() 
                ? request.getPhone().trim() : null);
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setRole(User.Role.employee);
            user.setIsActive(true);

            // Save user first to get generated ID
            User savedUser = userRepository.save(user);

            // Create Employee entity
            // IMPORTANT: With @MapsId, only set the user field - JPA will automatically set userId from user.getId()
            Employee employee = new Employee();
            employee.setUser(savedUser); // This will automatically set userId via @MapsId
            employee.setJobTitle(request.getJobTitle() != null && !request.getJobTitle().trim().isEmpty()
                ? request.getJobTitle().trim() : "Employee");
            employee.setHireDate(request.getHireDate() != null ? request.getHireDate() : LocalDate.now());

            // Save employee
            employeeRepository.save(employee);

            return ResponseEntity.status(201).body(savedUser);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Failed to create employee: " + e.getMessage()));
        }
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable Long id,
            @RequestBody EmployeeRequest request) {
        try {
            // Load existing user (employee being updated)
            Optional<User> employeeOpt = userRepository.findById(id);
            if (employeeOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User employee = employeeOpt.get();

            // Verify it's an employee
            if (employee.getRole() != User.Role.employee) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "User is not an employee"));
            }

            // Update user fields
            if (request.getName() != null && !request.getName().trim().isEmpty()) {
                employee.setName(request.getName().trim());
            }

            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                // Check if email is already taken by another user
                Optional<User> emailUser = userRepository.findByEmail(request.getEmail().trim());
                if (emailUser.isPresent() && !emailUser.get().getId().equals(id)) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email already in use"));
                }
                employee.setEmail(request.getEmail().trim());
            }

            if (request.getPhone() != null) {
                employee.setPhone(request.getPhone().trim().isEmpty() ? null : request.getPhone().trim());
            }

            // Update password if provided
            if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
                employee.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            }

            // Save updated user
            User updatedUser = userRepository.save(employee);

            // Update employee record if exists
            Optional<Employee> employeeEntityOpt = employeeRepository.findByUserId(id);
            if (employeeEntityOpt.isPresent()) {
                Employee employeeEntity = employeeEntityOpt.get();
                if (request.getJobTitle() != null && !request.getJobTitle().trim().isEmpty()) {
                    employeeEntity.setJobTitle(request.getJobTitle().trim());
                }
                if (request.getHireDate() != null) {
                    employeeEntity.setHireDate(request.getHireDate());
                }
                employeeRepository.save(employeeEntity);
            }

            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Failed to update employee: " + e.getMessage()));
        }
    }

    @DeleteMapping("/employees/{id}")
    @Transactional
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        try {
            // Load user (employee being deleted)
            Optional<User> employeeOpt = userRepository.findById(id);
            if (employeeOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User employee = employeeOpt.get();

            // Verify it's an employee
            if (employee.getRole() != User.Role.employee) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "User is not an employee"));
            }

            // Check if employee has assigned bookings
            Optional<Employee> employeeEntityOpt = employeeRepository.findByUserId(id);
            if (employeeEntityOpt.isEmpty()) {
                // No employee record exists, just delete user
                userRepository.delete(employee);
                return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
            }

            Employee employeeEntity = employeeEntityOpt.get();
            List<Booking> assignedBookings = bookingRepository.findByAssignedEmployee_UserId(id);

            // If employee has assigned bookings, reassign them to another employee
            if (!assignedBookings.isEmpty()) {
                // Get all other employees (excluding the one being deleted)
                List<Employee> allEmployees = employeeRepository.findAll();
                List<Employee> otherEmployees = allEmployees.stream()
                    .filter(e -> !e.getUserId().equals(id))
                    .toList();

                if (otherEmployees.isEmpty()) {
                    // No other employees available - cannot delete
                    return ResponseEntity.badRequest()
                        .body(Map.of("message", "Cannot delete employee: They have " + assignedBookings.size() 
                            + " assigned booking(s) and there are no other employees to reassign them to. "
                            + "Please create another employee first or manually reassign the bookings."));
                }

                // Find employee with least bookings (excluding the one being deleted)
                Employee targetEmployee = findEmployeeWithLeastBookings(otherEmployees);

                // Reassign all bookings to the target employee
                for (Booking booking : assignedBookings) {
                    booking.setAssignedEmployee(targetEmployee);
                    bookingRepository.save(booking);
                }

                // Return success message with reassignment info
                return ResponseEntity.ok(Map.of(
                    "message", "Employee deleted successfully. " + assignedBookings.size() 
                        + " booking(s) were reassigned to " + targetEmployee.getUser().getName() + "."
                ));
            }

            // No bookings assigned - safe to delete
            // Delete employee record first
            employeeRepository.delete(employeeEntity);

            // Delete user
            userRepository.delete(employee);

            return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Failed to delete employee: " + e.getMessage()));
        }
    }

    /**
     * Helper method to find employee with least bookings.
     * Used for reassigning bookings when deleting an employee.
     */
    private Employee findEmployeeWithLeastBookings(List<Employee> employees) {
        if (employees.isEmpty()) {
            return null;
        }

        Employee selectedEmployee = employees.get(0);
        long minBookings = bookingRepository.findByAssignedEmployee_UserId(selectedEmployee.getUserId()).size();

        for (Employee employee : employees) {
            long bookingCount = bookingRepository.findByAssignedEmployee_UserId(employee.getUserId()).size();
            if (bookingCount < minBookings) {
                minBookings = bookingCount;
                selectedEmployee = employee;
            }
        }

        return selectedEmployee;
    }
}
