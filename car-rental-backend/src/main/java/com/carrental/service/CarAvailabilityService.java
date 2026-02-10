package com.carrental.service;

import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Centralized service for checking car availability.
 * Availability is calculated based ONLY on booking date overlaps.
 * Car.status field is NOT used for availability checks.
 */
@Service
@RequiredArgsConstructor
public class CarAvailabilityService {
    private final BookingRepository bookingRepository;

    /**
     * Checks if a car is available for a given date range.
     * A car is available if it has NO overlapping bookings with status:
     * - pending
     * - confirmed
     * - active
     * 
     * Bookings with status 'cancelled' or 'completed' are ignored.
     * 
     * @param carId Car ID to check
     * @param pickupDatetime Requested pickup date/time
     * @param returnDatetime Requested return date/time
     * @param excludeBookingId Optional booking ID to exclude from check (for updates)
     * @return true if car is available, false otherwise
     */
    public boolean isCarAvailable(Long carId, LocalDateTime pickupDatetime, 
                                  LocalDateTime returnDatetime, Long excludeBookingId) {
        if (carId == null || pickupDatetime == null || returnDatetime == null) {
            return false;
        }
        
        if (returnDatetime.isBefore(pickupDatetime) || returnDatetime.isEqual(pickupDatetime)) {
            return false;
        }
        
        // Find overlapping bookings
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
            carId, pickupDatetime, returnDatetime, excludeBookingId);
        
        // Filter to only active bookings (pending, confirmed, active)
        List<Booking> activeOverlaps = overlappingBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.pending ||
                        b.getStatus() == Booking.BookingStatus.confirmed ||
                        b.getStatus() == Booking.BookingStatus.active)
            .toList();
        
        // Car is available if there are no active overlapping bookings
        return activeOverlaps.isEmpty();
    }

    /**
     * Checks if a car is available for a given date range (without excluding any booking).
     * 
     * @param carId Car ID to check
     * @param pickupDatetime Requested pickup date/time
     * @param returnDatetime Requested return date/time
     * @return true if car is available, false otherwise
     */
    public boolean isCarAvailable(Long carId, LocalDateTime pickupDatetime, 
                                  LocalDateTime returnDatetime) {
        return isCarAvailable(carId, pickupDatetime, returnDatetime, null);
    }
}
