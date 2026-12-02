package com.reeldev.payment.dto;

import com.reeldev.payment.model.Payment;
import com.reeldev.payment.model.PaymentStatus;
import com.reeldev.payment.model.PaymentType;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String paymentId,
        String bookingReference,
        BigDecimal amount,
        PaymentType paymentType,
        PaymentStatus status,
        String transactionReference,
        String message,
        Instant createdAt
) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getBookingReference(),
                payment.getAmount(),
                payment.getPaymentType(),
                payment.getStatus(),
                payment.getTransactionReference(),
                payment.getFailureReason(),
                payment.getCreatedAt());
    }
}