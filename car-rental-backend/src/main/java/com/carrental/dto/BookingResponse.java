package com.carrental.dto;

import com.carrental.entity.Booking;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long id;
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
    private LocalDateTime createdAt;

    // Static method to convert Booking entity to BookingResponse
    public static BookingResponse fromEntity(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setCustomerId(booking.getCustomer() != null ? booking.getCustomer().getId() : null);
        response.setCarId(booking.getCar() != null ? booking.getCar().getId() : null);
        response.setPickupLocationId(booking.getPickupLocation() != null ? booking.getPickupLocation().getId() : null);
        response.setDropoffLocationId(booking.getDropoffLocation() != null ? booking.getDropoffLocation().getId() : null);
        response.setPickupLocationText(booking.getPickupLocationText());
        response.setDropoffLocationText(booking.getDropoffLocationText());
        response.setPickupDatetime(booking.getPickupDatetime());
        response.setReturnDatetime(booking.getReturnDatetime());
        response.setTotalDays(booking.getTotalDays());
        response.setTotalPrice(booking.getTotalPrice());
        response.setStatus(booking.getStatus() != null ? booking.getStatus().name() : null);
        response.setAssignedEmployeeId(booking.getAssignedEmployee() != null ? booking.getAssignedEmployee().getUserId() : null);
        response.setCreatedAt(booking.getCreatedAt());
        return response;
    }
}
