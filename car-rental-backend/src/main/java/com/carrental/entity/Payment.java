package com.carrental.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method = PaymentMethod.wallet;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.pending;

    @Column(name = "transaction_ref", length = 100)
    private String transactionRef;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Card payment fields (optional)
    @Column(name = "card_holder_name", length = 100)
    private String cardHolderName;
    
    @Column(name = "card_number", length = 20)
    private String cardNumber; // Store last 4 digits only for security
    
    @Column(name = "expiry_date", length = 10)
    private String expiryDate;
    
    // Wallet payment fields (optional)
    @Column(name = "wallet_phone_number", length = 20)
    private String walletPhoneNumber;
    
    @Column(name = "wallet_id", length = 50)
    private String walletId;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum PaymentMethod {
        wallet, card, cash
    }

    public enum PaymentStatus {
        pending, paid, failed, refunded
    }
}
