package com.carrental.service;

import com.carrental.entity.Car;
import com.carrental.entity.Location;
import com.carrental.entity.User;
import com.carrental.repository.CarRepository;
import com.carrental.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing car business logic:
 * - Date range-based availability checking
 * - Car search with booking overlap validation
 * - Location validation
 */
@Service
@RequiredArgsConstructor
public class CarService {
    private final CarRepository carRepository;
    private final LocationRepository locationRepository;

    /**
     * Finds available cars for a given date range and location.
     * A car is available if it has NO overlapping bookings with status:
     * - pending
     * - confirmed
     * - active
     * 
     * Bookings with status 'cancelled' or 'completed' are ignored.
     * 
     * Note: Cars don't have a location field, so all cars are considered
     * available at all locations. The locationId is validated to ensure
     * the location exists, and will be used when creating the booking.
     * 
     * @param search Optional search term (brand, model, plate number)
     * @param type Optional car type filter
     * @param pickupDatetime Pickup date/time
     * @param returnDatetime Return date/time
     * @param locationId Pickup location ID (required, validated)
     * @return List of available cars
     * @throws IllegalArgumentException if validation fails
     */
    public List<Car> findAvailableCarsByDateRangeAndLocation(
            String search,
            Car.CarType type,
            LocalDateTime pickupDatetime,
            LocalDateTime returnDatetime,
            Long locationId) {
        
        // Validate dates
        if (pickupDatetime == null || returnDatetime == null) {
            throw new IllegalArgumentException("Pickup and return dates are required");
        }
        
        if (returnDatetime.isBefore(pickupDatetime) || returnDatetime.isEqual(pickupDatetime)) {
            throw new IllegalArgumentException("Return date must be after pickup date");
        }
        
        // Validate location exists
        if (locationId == null) {
            throw new IllegalArgumentException("Pickup location is required");
        }
        
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new IllegalArgumentException("Pickup location not found"));
        
        if (!location.getIsActive()) {
            throw new IllegalArgumentException("Selected pickup location is not active");
        }
        
        // Use repository method to find cars without overlapping bookings
        // Note: Location is validated but not used for filtering since cars don't have locations
        return carRepository.findAvailableCarsByDateRangeAndLocation(
            search, type, pickupDatetime, returnDatetime, locationId);
    }

    /**
     * Finds all cars (for managers/employees).
     * Uses status-based filtering as before.
     * 
     * @param search Optional search term
     * @param type Optional car type filter
     * @param status Optional car status filter
     * @return List of cars
     */
    public List<Car> findAllCars(String search, Car.CarType type, Car.CarStatus status) {
        return carRepository.searchCars(search, type, status);
    }
}
