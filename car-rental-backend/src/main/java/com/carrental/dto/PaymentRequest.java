package com.carrental.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentRequest {
    private Long bookingId;
    private String method;
    private BigDecimal amount;
    private String status;
    private String transactionRef;
    private LocalDateTime paidAt;
    
    // Card payment fields
    private String cardHolderName;
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    
    // Wallet payment fields
    private String walletPhoneNumber;
    private String walletId;
}
