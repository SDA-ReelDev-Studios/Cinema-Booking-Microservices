package com.reeldev.payment.repository;

import com.reeldev.payment.model.Payment;
import com.reeldev.payment.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    List<Payment> findByBookingReferenceOrderByCreatedAtAsc(String bookingReference);

    List<Payment> findAllByOrderByCreatedAtDesc();

    boolean existsByBookingReferenceAndStatus(String bookingReference, PaymentStatus status);
}