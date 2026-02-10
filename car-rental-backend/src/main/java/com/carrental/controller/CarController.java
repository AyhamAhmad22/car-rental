package com.carrental.controller;

import com.carrental.config.JwtUtil;
import com.carrental.dto.CarDetailsResponse;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import com.carrental.service.FirebaseStorageService;
import com.carrental.service.CarService;
import com.carrental.service.CarAvailabilityService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CarController {
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final FirebaseStorageService firebaseStorageService;
    private final CarService carService;
    private final CarAvailabilityService carAvailabilityService;

    /**
     * Get all cars - Public endpoint, no authentication required
     * 
     * Behavior depends on user role:
     * - CUSTOMER: Uses date range-based availability (pickupDate, returnDate, locationId REQUIRED)
     *   Returns only cars with NO overlapping bookings (pending, confirmed, active)
     *   Car status is NOT used for filtering - availability is calculated dynamically
     * - MANAGER/EMPLOYEE: Uses status-based filtering (existing behavior)
     * 
     * Query Parameters for CUSTOMERS:
     * - pickupDate: REQUIRED - ISO 8601 format (e.g., "2026-01-25T10:00:00")
     * - returnDate: REQUIRED - ISO 8601 format (e.g., "2026-01-28T10:00:00")
     * - locationId: REQUIRED - Pickup location ID
     * - search: Optional search term (brand, model, plate number)
     * - type: Optional car type filter
     * 
     * Query Parameters for MANAGERS/EMPLOYEES:
     * - search: Optional search term
     * - type: Optional car type filter
     * - status: Optional car status filter
     */
    @GetMapping
    public ResponseEntity<?> getCars(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String pickupDate,
            @RequestParam(required = false) String returnDate,
            @RequestParam(required = false) Long locationId,
            HttpServletRequest request) {
        
        try {
            // Try to extract user role from JWT token (optional - for role-based logic)
            User.Role userRole = null;
            try {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    Long userId = jwtUtil.extractUserId(token);
                    if (userId != null) {
                        Optional<User> userOpt = userRepository.findById(userId);
                        if (userOpt.isPresent()) {
                            userRole = userOpt.get().getRole();
                        }
                    }
                }
            } catch (Exception e) {
                // If token extraction fails, treat as unauthenticated (customer behavior)
            }
            
            // Determine if this is a customer request
            // Customer: no role OR role is customer, AND has required date/location parameters
            boolean isCustomerRequest = (userRole == null || userRole == User.Role.customer) &&
                                       (pickupDate != null && returnDate != null && locationId != null);
            
            if (isCustomerRequest) {
                // CUSTOMER: Use date range-based availability (car.status NOT used)
                try {
                    // Parse dates
                    DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                    LocalDateTime pickupDatetime = LocalDateTime.parse(pickupDate, formatter);
                    LocalDateTime returnDatetime = LocalDateTime.parse(returnDate, formatter);
                    
                    // Parse optional filters
                    Car.CarType carType = type != null ? Car.CarType.valueOf(type) : null;
                    
                    // Find available cars by date range and location
                    // Note: Location is validated but cars don't have location field,
                    // so all cars are considered available at all locations
                    List<Car> cars = carService.findAvailableCarsByDateRangeAndLocation(
                        search, carType, pickupDatetime, returnDatetime, locationId);
                    return ResponseEntity.ok(cars);
                } catch (DateTimeParseException e) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid date format. Use ISO 8601 format (e.g., '2026-01-25T10:00:00')"));
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", e.getMessage()));
                }
            } else {
                // MANAGER/EMPLOYEE: Use status-based filtering (existing behavior)
                // If status is not provided, pass null to show ALL cars (not just available)
                Car.CarStatus carStatus = null;
                if (status != null && !status.trim().isEmpty()) {
                    try {
                        carStatus = Car.CarStatus.valueOf(status);
                    } catch (IllegalArgumentException e) {
                        // Invalid status, pass null to show all cars
                        carStatus = null;
                    }
                }
                
                Car.CarType carType = type != null ? Car.CarType.valueOf(type) : null;
                
                // Use search method which handles null parameters (null status = all cars)
                List<Car> cars = carService.findAllCars(search, carType, carStatus);
                return ResponseEntity.ok(cars);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    /**
     * Get car by ID with optional availability check.
     * 
     * For customers: If pickupDate, returnDate, and locationId are provided,
     * availability is calculated based on booking overlaps for that date range.
     * 
     * For managers/employees: Returns car without availability check.
     * 
     * Query Parameters (optional, for availability check):
     * - pickupDate: ISO 8601 format (e.g., "2026-01-25T10:00:00")
     * - returnDate: ISO 8601 format (e.g., "2026-01-28T10:00:00")
     * - locationId: Pickup location ID
     * 
     * @param id Car ID
     * @param pickupDate Optional pickup date for availability check
     * @param returnDate Optional return date for availability check
     * @param locationId Optional location ID for availability check
     * @return CarDetailsResponse with availability information
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCarById(
            @PathVariable Long id,
            @RequestParam(required = false) String pickupDate,
            @RequestParam(required = false) String returnDate,
            @RequestParam(required = false) Long locationId) {
        
        Optional<Car> carOpt = carRepository.findById(id);
        if (carOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Car car = carOpt.get();
        
        // If date parameters are provided, check availability based on booking overlaps
        if (pickupDate != null && returnDate != null) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                LocalDateTime pickupDatetime = LocalDateTime.parse(pickupDate, formatter);
                LocalDateTime returnDatetime = LocalDateTime.parse(returnDate, formatter);
                
                // Check availability using centralized service
                boolean isAvailable = carAvailabilityService.isCarAvailable(
                    car.getId(), pickupDatetime, returnDatetime);
                
                String availabilityMessage = isAvailable 
                    ? "Available for the selected dates"
                    : "Not available for the selected dates - already booked";
                
                // Return CarDetailsResponse with availability info
                return ResponseEntity.ok(CarDetailsResponse.fromEntity(car, isAvailable, availabilityMessage));
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date format. Use ISO 8601 format (e.g., '2026-01-25T10:00:00')"));
            }
        }
        
        // No date parameters - return car without availability check (for managers/employees)
        return ResponseEntity.ok(car);
    }

    @PostMapping
    public ResponseEntity<?> createCar(@RequestBody Car car) {
        try {
            Car saved = carRepository.save(car);
            return ResponseEntity.status(201).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCar(@PathVariable Long id, @RequestBody Car car) {
        Optional<Car> existing = carRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        car.setId(id);
        Car updated = carRepository.save(car);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCar(@PathVariable Long id) {
        if (carRepository.existsById(id)) {
            carRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Upload car image - MANAGER ONLY
     * 
     * @param id Car ID
     * @param file Image file (MultipartFile)
     * @param request HttpServletRequest for JWT extraction
     * @return Updated car with imageUrl
     */
    @PostMapping("/{id}/image")
    public ResponseEntity<?> uploadCarImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            // Extract user info from JWT token - REQUIRED
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
            }

            Long loggedInUserId;
            User.Role userRole;
            try {
                String token = authHeader.substring(7);
                loggedInUserId = jwtUtil.extractUserId(token);
                if (loggedInUserId == null) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid token"));
                }

                Optional<User> userOpt = userRepository.findById(loggedInUserId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "User not found"));
                }
                userRole = userOpt.get().getRole();
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired token"));
            }

            // Only MANAGER can upload images
            if (userRole != User.Role.manager) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied. Only managers can upload car images."));
            }

            // Validate file
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "File is required"));
            }

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "File must be an image (jpg, png, etc.)"));
            }

            // Find car
            Optional<Car> carOpt = carRepository.findById(id);
            if (carOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Car not found"));
            }

            Car car = carOpt.get();

            // Delete old image if exists
            if (car.getImageUrl() != null && !car.getImageUrl().isEmpty()) {
                firebaseStorageService.deleteImage(car.getImageUrl());
            }

            // Upload new image to Firebase Storage
            String imageUrl;
            try {
                imageUrl = firebaseStorageService.uploadImage(file, "cars");
            } catch (IOException e) {
                // Check if error is due to Firebase not being configured
                if (e.getMessage() != null && e.getMessage().contains("not configured")) {
                    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(Map.of("error", "Image upload is not available. Firebase Storage is not configured."));
                }
                throw e; // Re-throw other IO exceptions
            }

            // Update car with new image URL
            car.setImageUrl(imageUrl);
            Car updatedCar = carRepository.save(car);

            return ResponseEntity.ok(updatedCar);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Failed to upload image: " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to upload image: " + e.getMessage()));
        }
    }
}
