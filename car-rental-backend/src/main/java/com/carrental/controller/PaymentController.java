package com.carrental.controller;

import com.carrental.dto.PaymentRequest;
import com.carrental.entity.Booking;
import com.carrental.entity.Payment;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.PaymentRepository;
import com.carrental.service.EmployeeAssignmentService;
import com.carrental.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final EmployeeAssignmentService employeeAssignmentService;
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequest request) {
        try {
            // Validate required fields
            if (request.getBookingId() == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Booking ID is required"));
            }

            // Load Booking entity
            Optional<Booking> bookingOpt = bookingRepository.findById(request.getBookingId());
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Booking not found"));
            }
            Booking booking = bookingOpt.get();

            // Check if payment already exists for this booking (OneToOne relationship)
            Optional<Payment> existingPayment = paymentRepository.findByBooking(booking);
            if (existingPayment.isPresent()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Payment already exists for this booking"));
            }

            // Create Payment entity
            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(request.getAmount());
            
            // Set payment method
            if (request.getMethod() != null) {
                try {
                    payment.setMethod(Payment.PaymentMethod.valueOf(request.getMethod()));
                } catch (IllegalArgumentException e) {
                    payment.setMethod(Payment.PaymentMethod.wallet);
                }
            } else {
                payment.setMethod(Payment.PaymentMethod.wallet);
            }

            // Set payment status
            if (request.getStatus() != null) {
                try {
                    payment.setStatus(Payment.PaymentStatus.valueOf(request.getStatus()));
                } catch (IllegalArgumentException e) {
                    payment.setStatus(Payment.PaymentStatus.pending);
                }
            } else {
                payment.setStatus(Payment.PaymentStatus.pending);
            }

            // Set optional fields
            payment.setTransactionRef(request.getTransactionRef());
            payment.setPaidAt(request.getPaidAt());
            
            // Set payment method-specific fields
            if (Payment.PaymentMethod.card.name().equalsIgnoreCase(request.getMethod())) {
                // Card payment - store card details (mask card number for security)
                payment.setCardHolderName(request.getCardHolderName());
                if (request.getCardNumber() != null && request.getCardNumber().length() >= 4) {
                    // Store only last 4 digits
                    String last4 = request.getCardNumber().substring(
                        request.getCardNumber().length() - 4);
                    payment.setCardNumber("****" + last4);
                }
                payment.setExpiryDate(request.getExpiryDate());
            } else if (Payment.PaymentMethod.wallet.name().equalsIgnoreCase(request.getMethod())) {
                // Wallet payment - store wallet info
                payment.setWalletPhoneNumber(request.getWalletPhoneNumber());
                payment.setWalletId(request.getWalletId());
            }
            // Cash payment - no additional fields needed

            // Save payment
            Payment saved = paymentRepository.save(payment);

            // After payment creation, update booking status to confirmed
            // Payment creation means booking is confirmed (customer has paid)
            // Use BookingService to update status (this also updates car status)
            if (booking.getStatus() != Booking.BookingStatus.confirmed) {
                booking = bookingService.updateBookingStatus(booking, Booking.BookingStatus.confirmed);
            }
            
            // Auto-assign employee if not already assigned
            if (booking.getAssignedEmployee() == null) {
                employeeAssignmentService.assignEmployeeToBooking(booking);
                bookingRepository.save(booking);
            }

            return ResponseEntity.status(201).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Failed to create payment: " + e.getMessage()));
        }
    }
}
