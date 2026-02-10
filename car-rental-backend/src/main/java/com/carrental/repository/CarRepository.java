package com.carrental.repository;

import com.carrental.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByStatus(Car.CarStatus status);
    List<Car> findByType(Car.CarType type);
    
    /**
     * Search cars with filters (for managers/employees).
     * Uses status-based filtering.
     */
    @Query("SELECT c FROM Car c WHERE " +
           "(:search IS NULL OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.model) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.plateNumber) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:type IS NULL OR c.type = :type) AND " +
           "(:status IS NULL OR c.status = :status)")
    List<Car> searchCars(@Param("search") String search,
                         @Param("type") Car.CarType type,
                         @Param("status") Car.CarStatus status);
    
    /**
     * Finds available cars for a given date range and location.
     * A car is available if it has NO overlapping bookings with status:
     * - pending
     * - confirmed
     * - active
     * 
     * Bookings with status 'cancelled' or 'completed' are ignored.
     * 
     * Date overlap logic:
     * Two date ranges overlap if:
     * - existing.pickupDatetime <= new.returnDatetime AND
     * - existing.returnDatetime >= new.pickupDatetime
     * 
     * Availability is calculated dynamically based on booking overlaps.
     * Car status (c.status) is NOT used in this query.
     * 
     * Note: The locationId parameter is accepted for API consistency and is validated
     * in the service layer, but cars don't have a location field in the current data model.
     * All cars are considered available at all locations. The locationId will be used
     * when creating the booking to specify the pickup location.
     * 
     * @param search Optional search term (brand, model, plate number)
     * @param type Optional car type filter
     * @param pickupDatetime Pickup date/time for the new booking
     * @param returnDatetime Return date/time for the new booking
     * @param locationId Pickup location ID (validated in service layer, not used for filtering)
     * @return List of cars that are available for the given date range
     */
    @Query("SELECT DISTINCT c FROM Car c WHERE " +
           "(:search IS NULL OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.model) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.plateNumber) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:type IS NULL OR c.type = :type) AND " +
           "(:locationId IS NULL OR 1=1) AND " +
           "NOT EXISTS (" +
           "  SELECT 1 FROM Booking b WHERE b.car.id = c.id AND " +
           "  b.status IN ('pending', 'confirmed', 'active') AND " +
           "  (b.pickupDatetime <= :returnDatetime AND b.returnDatetime >= :pickupDatetime)" +
           ")")
    List<Car> findAvailableCarsByDateRangeAndLocation(
        @Param("search") String search,
        @Param("type") Car.CarType type,
        @Param("pickupDatetime") LocalDateTime pickupDatetime,
        @Param("returnDatetime") LocalDateTime returnDatetime,
        @Param("locationId") Long locationId);
}
