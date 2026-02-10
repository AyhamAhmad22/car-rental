package com.carrental.repository;

import com.carrental.entity.Booking;
import com.carrental.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomer(User customer);
    List<Booking> findByAssignedEmployee_UserId(Long employeeId);
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    /**
     * Finds bookings for a car that overlap with the given date range.
     * Two bookings overlap if their date ranges intersect.
     * 
     * @param carId Car ID
     * @param pickupDatetime New pickup date/time
     * @param returnDatetime New return date/time
     * @param excludeBookingId Booking ID to exclude from results (for updates)
     * @return List of overlapping bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.car.id = :carId " +
           "AND (:excludeBookingId IS NULL OR b.id != :excludeBookingId) " +
           "AND ((b.pickupDatetime <= :returnDatetime AND b.returnDatetime >= :pickupDatetime))")
    List<Booking> findOverlappingBookings(
        @Param("carId") Long carId,
        @Param("pickupDatetime") LocalDateTime pickupDatetime,
        @Param("returnDatetime") LocalDateTime returnDatetime,
        @Param("excludeBookingId") Long excludeBookingId);
    
    /**
     * Finds active bookings (pending, confirmed, or active) for a car.
     * 
     * @param carId Car ID
     * @return List of active bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.car.id = :carId " +
           "AND b.status IN ('pending', 'confirmed', 'active')")
    List<Booking> findByCarIdAndActiveStatus(@Param("carId") Long carId);
}
