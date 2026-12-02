package com.reeldev.payment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(length = 40)
    private String paymentId;

    @Column(nullable = false, unique = true, updatable = false, length = 80)
    private String idempotencyKey;

    @Column(nullable = false, updatable = false, length = 40)
    private String bookingReference;

    @Column(nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private PaymentType paymentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 10)
    private PaymentStatus status;

    @Column(unique = true, updatable = false, length = 40)
    private String transactionReference;

    @Column(updatable = false, length = 120)
    private String failureReason;

    /**
     * Set only on SUCCESS. Its unique constraint lets the database itself guarantee
     * one successful payment per booking (MySQL allows many NULLs in a unique column).
     */
    @Column(unique = true, updatable = false, length = 40)
    private String paidBookingReference;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Payment() {
        // required by JPA
    }

    public Payment(String paymentId, String idempotencyKey, String bookingReference, BigDecimal amount,
                   PaymentType paymentType, PaymentStatus status,
                   String transactionReference, String failureReason) {
        this.paymentId = paymentId;
        this.idempotencyKey = idempotencyKey;
        this.bookingReference = bookingReference;
        this.amount = amount;
        this.paymentType = paymentType;
        this.status = status;
        this.transactionReference = transactionReference;
        this.failureReason = failureReason;
        this.paidBookingReference = status == PaymentStatus.SUCCESS ? bookingReference : null;
        this.createdAt = Instant.now();
    }

    public String getPaymentId() { return paymentId; }
    public String getBookingReference() { return bookingReference; }
    public BigDecimal getAmount() { return amount; }
    public PaymentType getPaymentType() { return paymentType; }
    public PaymentStatus getStatus() { return status; }
    public String getTransactionReference() { return transactionReference; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
}