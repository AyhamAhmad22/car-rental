package com.carrental.controller;

import com.carrental.config.JwtUtil;
import com.carrental.dto.BookingRequest;
import com.carrental.dto.BookingResponse;
import com.carrental.dto.BookingDetailsResponse;
import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.Employee;
import com.carrental.entity.Location;
import com.carrental.entity.User;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.EmployeeRepository;
import com.carrental.repository.LocationRepository;
import com.carrental.repository.UserRepository;
import com.carrental.service.EmployeeAssignmentService;
import com.carrental.service.BookingService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookingController {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final LocationRepository locationRepository;
    private final EmployeeRepository employeeRepository;
    private final EntityManager entityManager;
    private final JwtUtil jwtUtil;
    private final EmployeeAssignmentService employeeAssignmentService;
    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<?> getBookings(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String status) {
        
        try {
            List<Booking> bookings;
            
            if (customerId != null) {
                Optional<User> customer = userRepository.findById(customerId);
                if (customer.isPresent()) {
                    bookings = bookingRepository.findByCustomer(customer.get());
                } else {
                    bookings = List.of();
                }
            } else if (employeeId != null) {
                bookings = bookingRepository.findByAssignedEmployee_UserId(employeeId);
            } else {
                bookings = bookingRepository.findAll();
            }
            
            if (status != null) {
                bookings = bookings.stream()
                        .filter(b -> b.getStatus().name().equalsIgnoreCase(status))
                        .toList();
            }
            
            // Convert Booking entities to BookingResponse DTOs
            List<BookingResponse> responses = bookings.stream()
                    .map(BookingResponse::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    @GetMapping("/employee")
    public ResponseEntity<?> getEmployeeBookings(
            @RequestParam(required = false) Long employeeId) {
        try {
            List<Booking> bookings;
            
            if (employeeId != null) {
                bookings = bookingRepository.findByAssignedEmployee_UserId(employeeId);
            } else {
                // Return all bookings with assigned employees
                List<Booking> allBookings = bookingRepository.findAll();
                bookings = allBookings.stream()
                    .filter(b -> b.getAssignedEmployee() != null)
                    .collect(Collectors.toList());
            }
            
            // Convert to DTOs
            List<BookingResponse> responses = bookings.stream()
                    .map(BookingResponse::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(BookingDetailsResponse.fromEntity(bookingOpt.get()));
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        try {
            // Validate required fields
            if (request.getCarId() == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Car ID is required"));
            }

            // Load Customer
            Long customerId = request.getCustomerId();
            if (customerId == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer ID is required"));
            }
            
            Optional<User> customerOpt = userRepository.findById(customerId);
            if (customerOpt.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer not found"));
            }
            User customer = customerOpt.get();

            // Use BookingService to create booking (includes validation and car status update)
            Booking saved = bookingService.createBooking(request, customer);

            // Set pickup location (optional)
            if (request.getPickupLocationId() != null) {
                Optional<Location> pickupLocationOpt = locationRepository.findById(request.getPickupLocationId());
                pickupLocationOpt.ifPresent(saved::setPickupLocation);
            }
            saved.setPickupLocationText(request.getPickupLocationText());

            // Set dropoff location (optional)
            if (request.getDropoffLocationId() != null) {
                Optional<Location> dropoffLocationOpt = locationRepository.findById(request.getDropoffLocationId());
                dropoffLocationOpt.ifPresent(saved::setDropoffLocation);
            }
            saved.setDropoffLocationText(request.getDropoffLocationText());

            // Set assigned employee (optional - if provided in request)
            if (request.getAssignedEmployeeId() != null) {
                try {
                    Employee employee = entityManager.getReference(Employee.class, request.getAssignedEmployeeId());
                    saved.setAssignedEmployee(employee);
                } catch (Exception e) {
                    // Employee might not exist, skip assignment
                }
            }

            // Save again with location and employee info
            saved = bookingRepository.save(saved);

            // Auto-assign employee if booking is confirmed/active and no employee assigned
            if (saved.getAssignedEmployee() == null && 
                (saved.getStatus() == Booking.BookingStatus.confirmed || 
                 saved.getStatus() == Booking.BookingStatus.active)) {
                employeeAssignmentService.assignEmployeeToBooking(saved);
                saved = bookingRepository.save(saved);
            }

            return ResponseEntity.status(201).body(BookingResponse.fromEntity(saved));
        } catch (IllegalArgumentException e) {
            // Validation errors (date overlap, car unavailable, etc.)
            return ResponseEntity.status(409) // 409 Conflict for booking conflicts
                .body(Map.of("message", e.getMessage(), "error", "Booking conflict"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Failed to create booking: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findById(id);
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Booking booking = bookingOpt.get();
            String newStatusStr = request.get("status");
            if (newStatusStr == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Status is required"));
            }
            
            Booking.BookingStatus newStatus;
            try {
                newStatus = Booking.BookingStatus.valueOf(newStatusStr);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid status: " + newStatusStr));
            }
            
            // Use BookingService to update status (includes car status update)
            Booking updated = bookingService.updateBookingStatus(booking, newStatus);
            
            // Auto-assign employee if booking is confirmed/active and no employee assigned
            if (updated.getAssignedEmployee() == null && 
                (newStatus == Booking.BookingStatus.confirmed || 
                 newStatus == Booking.BookingStatus.active)) {
                employeeAssignmentService.assignEmployeeToBooking(updated);
                updated = bookingRepository.save(updated);
            }
            
            return ResponseEntity.ok(BookingResponse.fromEntity(updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Endpoint to create employee records for users with role='employee' that don't have employee records.
     * This fixes the issue where users exist but employees table is empty.
     */
    @PostMapping("/create-employee-records")
    public ResponseEntity<?> createEmployeeRecords() {
        try {
            // Get all users with role='employee'
            List<User> employeeUsers = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.Role.employee)
                    .collect(Collectors.toList());

            int createdCount = 0;
            for (User user : employeeUsers) {
                // Check if employee record already exists
                Optional<Employee> existingEmployee = employeeRepository.findByUserId(user.getId());
                if (existingEmployee.isEmpty()) {
                    // Create employee record
                    Employee employee = new Employee();
                    employee.setUserId(user.getId());
                    employee.setUser(user);
                    employee.setJobTitle("Employee");
                    employeeRepository.save(employee);
                    createdCount++;
                    System.out.println("Created employee record for user: " + user.getEmail());
                }
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Employee records created",
                    "createdCount", createdCount,
                    "totalEmployeeUsers", employeeUsers.size()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Failed to create employee records: " + e.getMessage()));
        }
    }

    /**
     * Endpoint to assign employees to existing bookings that don't have employees assigned.
     * This is a one-time fix for existing data.
     * Only accessible by managers (can add security later).
     */
    @PostMapping("/assign-employees")
    public ResponseEntity<?> assignEmployeesToExistingBookings() {
        try {
            // Check if employees exist
            long employeeCount = employeeRepository.count();
            System.out.println("AssignEmployees: Found " + employeeCount + " employees");
            
            if (employeeCount == 0) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No employees found in database",
                    "message", "Please create employees first. Employees must exist in the 'employees' table."
                ));
            }

            // Get all bookings
            List<Booking> allBookings = bookingRepository.findAll();
            System.out.println("AssignEmployees: Total bookings: " + allBookings.size());

            // Get all bookings that are confirmed/active but don't have employees assigned
            List<Booking> unassignedBookings = allBookings.stream()
                    .filter(b -> b.getAssignedEmployee() == null)
                    .filter(b -> b.getStatus() == Booking.BookingStatus.confirmed || 
                                 b.getStatus() == Booking.BookingStatus.active ||
                                 b.getStatus() == Booking.BookingStatus.pending) // Also assign pending bookings
                    .collect(Collectors.toList());

            System.out.println("AssignEmployees: Unassigned bookings (confirmed/active/pending): " + unassignedBookings.size());

            // Also try to assign any booking without employee (regardless of status)
            if (unassignedBookings.isEmpty()) {
                unassignedBookings = allBookings.stream()
                        .filter(b -> b.getAssignedEmployee() == null)
                        .collect(Collectors.toList());
                System.out.println("AssignEmployees: Found " + unassignedBookings.size() + " bookings without employees (any status)");
            }

            int assignedCount = 0;
            int failedCount = 0;
            
            for (Booking booking : unassignedBookings) {
                try {
                    System.out.println("AssignEmployees: Processing booking " + booking.getId() + " (status: " + booking.getStatus() + ")");
                    if (employeeAssignmentService.assignEmployeeToBooking(booking)) {
                        bookingRepository.save(booking);
                        assignedCount++;
                        System.out.println("AssignEmployees: Successfully assigned employee to booking " + booking.getId());
                    } else {
                        failedCount++;
                        System.out.println("AssignEmployees: Failed to assign employee to booking " + booking.getId());
                    }
                } catch (Exception e) {
                    failedCount++;
                    System.out.println("AssignEmployees: Error assigning to booking " + booking.getId() + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Employees assignment completed",
                    "assignedCount", assignedCount,
                    "failedCount", failedCount,
                    "totalUnassigned", unassignedBookings.size(),
                    "employeeCount", employeeCount
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Failed to assign employees: " + e.getMessage()));
        }
    }
}
