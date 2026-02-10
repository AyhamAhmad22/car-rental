package com.carrental.controller;

import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatisticsController {
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;

    @GetMapping
    public ResponseEntity<Map<String, Long>> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        
        // Count customers
        long customersCount = userRepository.findByRole(User.Role.customer).size();
        stats.put("customers", customersCount);
        
        // Count employees
        long employeesCount = userRepository.findByRole(User.Role.employee).size();
        stats.put("employees", employeesCount);
        
        // Count cars
        long carsCount = carRepository.count();
        stats.put("cars", carsCount);
        
        // Count total bookings
        long totalBookingsCount = bookingRepository.count();
        stats.put("totalBookings", totalBookingsCount);
        
        // Count active bookings
        long activeBookingsCount = bookingRepository.findByStatus(Booking.BookingStatus.active).size();
        stats.put("activeBookings", activeBookingsCount);
        
        // Count cancelled bookings
        long cancelledBookingsCount = bookingRepository.findByStatus(Booking.BookingStatus.cancelled).size();
        stats.put("cancelledBookings", cancelledBookingsCount);
        
        return ResponseEntity.ok(stats);
    }
}
