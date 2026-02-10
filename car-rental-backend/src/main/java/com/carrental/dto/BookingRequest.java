package com.carrental.dto;

import com.carrental.entity.Booking;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BookingRequest {
    private Long customerId;
    private Long carId;
    private Long pickupLocationId;
    private Long dropoffLocationId;
    private String pickupLocationText;
    private String dropoffLocationText;
    private LocalDateTime pickupDatetime;
    private LocalDateTime returnDatetime;
    private Integer totalDays;
    private BigDecimal totalPrice;
    private String status;
    private Long assignedEmployeeId;
}
