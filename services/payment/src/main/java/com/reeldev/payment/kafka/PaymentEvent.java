package com.reeldev.payment.kafka;

import com.reeldev.payment.dto.PaymentRequest;
import com.reeldev.payment.model.Payment;
import com.reeldev.payment.model.PaymentType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 --- Payload of payment-succeeded and payment-failed.
 --- "bookingRef" must keep this exact name: seat-inventory reads it to find its seats.
 */
public record PaymentEvent(
        String bookingRef,
        Long userId,
        String paymentId,
        BigDecimal amount,
        PaymentType paymentType,
        String transactionReference,
        String failureReason,
        String customerEmail,
        String customerPhone,
        Instant occurredAt
) {

    public static PaymentEvent of(Payment payment, PaymentRequest request) {
        return new PaymentEvent(
                payment.getBookingReference(),
                request.userId(),
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getPaymentType(),
                payment.getTransactionReference(),
                payment.getFailureReason(),
                request.customerEmail(),
                request.customerPhone(),
                payment.getCreatedAt());
    }
}