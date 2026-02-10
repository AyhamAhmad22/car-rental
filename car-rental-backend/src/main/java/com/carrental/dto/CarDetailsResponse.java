package com.carrental.dto;

import com.carrental.entity.Car;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for car details with availability information.
 * Includes the car data plus availability status for a specific date range.
 */
@Data
public class CarDetailsResponse {
    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private String type; // CarType enum as String
    private String plateNumber;
    private BigDecimal dailyPrice;
    private String status; // CarStatus enum as String (database field, not used for availability)
    private Integer seats;
    private String transmission; // Transmission enum as String
    private String fuelType; // FuelType enum as String
    private String imageUrl;
    private LocalDateTime createdAt;
    
    // Availability information (computed, not from database)
    private Boolean isAvailable; // true if car is available for the requested date range
    private String availabilityMessage; // Human-readable availability message

    /**
     * Convert Car entity to CarDetailsResponse with availability check.
     * 
     * @param car Car entity
     * @param isAvailable Availability status for the requested date range
     * @param availabilityMessage Optional message explaining availability
     * @return CarDetailsResponse
     */
    public static CarDetailsResponse fromEntity(Car car, boolean isAvailable, String availabilityMessage) {
        if (car == null) {
            return null;
        }
        
        CarDetailsResponse response = new CarDetailsResponse();
        response.setId(car.getId());
        response.setBrand(car.getBrand());
        response.setModel(car.getModel());
        response.setYear(car.getYear());
        response.setType(car.getType() != null ? car.getType().name() : null);
        response.setPlateNumber(car.getPlateNumber());
        response.setDailyPrice(car.getDailyPrice());
        response.setStatus(car.getStatus() != null ? car.getStatus().name() : null);
        response.setSeats(car.getSeats());
        response.setTransmission(car.getTransmission() != null ? car.getTransmission().name() : null);
        response.setFuelType(car.getFuelType() != null ? car.getFuelType().name() : null);
        response.setImageUrl(car.getImageUrl());
        response.setCreatedAt(car.getCreatedAt());
        response.setIsAvailable(isAvailable);
        response.setAvailabilityMessage(availabilityMessage);
        return response;
    }
}
