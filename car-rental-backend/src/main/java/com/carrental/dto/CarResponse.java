package com.carrental.dto;

import com.carrental.entity.Car;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CarResponse {
    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private String type; // CarType enum as String
    private String plateNumber;
    private BigDecimal dailyPrice;
    private String status; // CarStatus enum as String
    private Integer seats;
    private String transmission; // Transmission enum as String
    private String fuelType; // FuelType enum as String
    private String imageUrl;
    private LocalDateTime createdAt;

    // Static method to convert Car entity to CarResponse
    public static CarResponse fromEntity(Car car) {
        if (car == null) {
            return null;
        }
        
        CarResponse response = new CarResponse();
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
        return response;
    }
}
