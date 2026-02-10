package com.carrental.service;

import com.carrental.dto.BookingRequest;
import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.service.CarAvailabilityService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing booking business logic:
 * - Date overlap validation
 * - Car status management
 * - Booking creation and status updates
 */
@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final EntityManager entityManager;
    private final CarAvailabilityService carAvailabilityService;

    /**
     * Validates if a booking can be created for the given car and dates.
     * Checks:
     * 1. Car exists and is available
     * 2. No overlapping bookings exist for the same car
     * 
     * @param carId Car ID
     * @param pickupDatetime Pickup date/time
     * @param returnDatetime Return date/time
     * @param excludeBookingId Optional booking ID to exclude from overlap check (for updates)
     * @throws IllegalArgumentException if validation fails
     */
    public void validateBookingAvailability(Long carId, LocalDateTime pickupDatetime, 
                                           LocalDateTime returnDatetime, Long excludeBookingId) {
        // Validate dates
        if (pickupDatetime == null || returnDatetime == null) {
            throw new IllegalArgumentException("Pickup and return dates are required");
        }
        
        if (returnDatetime.isBefore(pickupDatetime) || returnDatetime.isEqual(pickupDatetime)) {
            throw new IllegalArgumentException("Return date must be after pickup date");
        }
        
        // Check if car exists and lock it to prevent concurrent modifications
        // Using pessimistic lock to prevent race conditions
        Car car = entityManager.find(Car.class, carId, LockModeType.PESSIMISTIC_WRITE);
        if (car == null) {
            throw new IllegalArgumentException("Car not found");
        }
        
        // Check availability using centralized service (based on booking overlaps only)
        // Do NOT check car.status - availability is calculated dynamically
        boolean isAvailable = carAvailabilityService.isCarAvailable(
            carId, pickupDatetime, returnDatetime, excludeBookingId);
        
        if (!isAvailable) {
            // Find the conflicting booking for error message
            List<Booking> overlappingBookings = findOverlappingBookings(
                carId, pickupDatetime, returnDatetime, excludeBookingId);
            
            List<Booking> activeOverlaps = overlappingBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.pending ||
                            b.getStatus() == Booking.BookingStatus.confirmed ||
                            b.getStatus() == Booking.BookingStatus.active)
                .toList();
            
            if (!activeOverlaps.isEmpty()) {
                Booking conflict = activeOverlaps.get(0);
                throw new IllegalArgumentException(
                    String.format("Car is already booked from %s to %s (Booking #%d, Status: %s)",
                        conflict.getPickupDatetime(),
                        conflict.getReturnDatetime(),
                        conflict.getId(),
                        conflict.getStatus().name()));
            } else {
                throw new IllegalArgumentException("Car is not available for the selected date range");
            }
        }
    }

    /**
     * Finds bookings that overlap with the given date range for a specific car.
     * Two bookings overlap if:
     * - New pickup is between existing pickup and return, OR
     * - New return is between existing pickup and return, OR
     * - New booking completely contains existing booking, OR
     * - Existing booking completely contains new booking
     * 
     * @param carId Car ID
     * @param pickupDatetime New pickup date/time
     * @param returnDatetime New return date/time
     * @param excludeBookingId Booking ID to exclude from results (for updates)
     * @return List of overlapping bookings
     */
    public List<Booking> findOverlappingBookings(Long carId, LocalDateTime pickupDatetime,
                                                 LocalDateTime returnDatetime, Long excludeBookingId) {
        return bookingRepository.findOverlappingBookings(
            carId, pickupDatetime, returnDatetime, excludeBookingId);
    }

    /**
     * Updates car status based on booking status.
     * - pending/confirmed/active → unavailable (prevents double booking)
     * - completed/cancelled → available (if no other active bookings)
     * 
     * @param car Car to update
     * @param bookingStatus New booking status
     */
    @Transactional
    public void updateCarStatusForBooking(Car car, Booking.BookingStatus bookingStatus) {
        if (bookingStatus == Booking.BookingStatus.pending ||
            bookingStatus == Booking.BookingStatus.confirmed || 
            bookingStatus == Booking.BookingStatus.active) {
            // Car is reserved or being rented - make it unavailable
            // This prevents double booking even for pending bookings
            car.setStatus(Car.CarStatus.unavailable);
            carRepository.save(car);
        } else if (bookingStatus == Booking.BookingStatus.completed || 
                   bookingStatus == Booking.BookingStatus.cancelled) {
            // Check if there are other active bookings for this car
            // Exclude the current booking from the check
            boolean hasActiveBookings = hasActiveBookingsExcluding(car.getId(), null);
            
            if (!hasActiveBookings) {
                // No other active bookings, car can be available again
                car.setStatus(Car.CarStatus.available);
                carRepository.save(car);
            }
            // If has active bookings, keep car as unavailable
        }
    }

    /**
     * Checks if a car has any active bookings (pending, confirmed, or active).
     * 
     * @param carId Car ID
     * @return true if car has active bookings
     */
    public boolean hasActiveBookings(Long carId) {
        List<Booking> activeBookings = bookingRepository.findByCarIdAndActiveStatus(carId);
        return !activeBookings.isEmpty();
    }

    /**
     * Checks if a car has any active bookings excluding a specific booking.
     * Used when checking if car can be made available after a booking is completed/cancelled.
     * 
     * @param carId Car ID
     * @param excludeBookingId Booking ID to exclude from check
     * @return true if car has other active bookings
     */
    public boolean hasActiveBookingsExcluding(Long carId, Long excludeBookingId) {
        List<Booking> activeBookings = bookingRepository.findByCarIdAndActiveStatus(carId);
        if (excludeBookingId == null) {
            return !activeBookings.isEmpty();
        }
        // Filter out the excluded booking
        return activeBookings.stream()
            .anyMatch(b -> !b.getId().equals(excludeBookingId));
    }

    /**
     * Validates and creates a booking.
     * 
     * @param request Booking request
     * @param customer Customer creating the booking
     * @return Created booking
     * @throws IllegalArgumentException if validation fails
     */
    @Transactional
    public Booking createBooking(BookingRequest request, User customer) {
        // Validate booking availability
        validateBookingAvailability(
            request.getCarId(),
            request.getPickupDatetime(),
            request.getReturnDatetime(),
            null // No booking to exclude for new bookings
        );
        
        // Load car with pessimistic lock to prevent concurrent bookings
        Car car = entityManager.find(Car.class, request.getCarId(), LockModeType.PESSIMISTIC_WRITE);
        if (car == null) {
            throw new IllegalArgumentException("Car not found");
        }
        
        // Create booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setCar(car);
        booking.setPickupDatetime(request.getPickupDatetime());
        booking.setReturnDatetime(request.getReturnDatetime());
        booking.setTotalDays(request.getTotalDays());
        booking.setTotalPrice(request.getTotalPrice());
        
        // Set status
        if (request.getStatus() != null) {
            try {
                booking.setStatus(Booking.BookingStatus.valueOf(request.getStatus()));
            } catch (IllegalArgumentException e) {
                booking.setStatus(Booking.BookingStatus.pending);
            }
        } else {
            booking.setStatus(Booking.BookingStatus.pending);
        }
        
        // Save booking
        Booking savedBooking = bookingRepository.save(booking);
        
        // Update car status for ANY booking status (pending, confirmed, active)
        // This prevents double booking - car becomes unavailable immediately
        updateCarStatusForBooking(car, savedBooking.getStatus());
        
        return savedBooking;
    }

    /**
     * Updates booking status and manages car status accordingly.
     * Also validates date overlaps if status is being changed to confirmed/active.
     * 
     * @param booking Booking to update
     * @param newStatus New booking status
     * @return Updated booking
     */
    @Transactional
    public Booking updateBookingStatus(Booking booking, Booking.BookingStatus newStatus) {
        Booking.BookingStatus oldStatus = booking.getStatus();
        
        // If status is changing to confirmed/active, validate no overlaps
        // (in case dates were changed)
        if ((newStatus == Booking.BookingStatus.confirmed || 
             newStatus == Booking.BookingStatus.active) &&
            oldStatus != newStatus) {
            validateBookingAvailability(
                booking.getCar().getId(),
                booking.getPickupDatetime(),
                booking.getReturnDatetime(),
                booking.getId() // Exclude current booking from overlap check
            );
        }
        
        booking.setStatus(newStatus);
        Booking savedBooking = bookingRepository.save(booking);
        
        // Update car status based on new status
        updateCarStatusForBooking(booking.getCar(), newStatus);
        
        return savedBooking;
    }
}
