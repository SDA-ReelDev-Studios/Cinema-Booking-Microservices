package com.reeldev.payment.service;

import com.reeldev.payment.dto.PaymentRequest;
import com.reeldev.payment.exception.BookingAlreadyPaidException;
import com.reeldev.payment.exception.IdempotencyKeyReuseException;
import com.reeldev.payment.exception.PaymentNotFoundException;
import com.reeldev.payment.gateway.GatewayResult;
import com.reeldev.payment.gateway.PaymentGateway;
import com.reeldev.payment.kafka.PaymentEvent;
import com.reeldev.payment.kafka.PaymentEventPublisher;
import com.reeldev.payment.model.Payment;
import com.reeldev.payment.model.PaymentStatus;
import com.reeldev.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final PaymentEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentGateway paymentGateway,
                          PaymentEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
        this.eventPublisher = eventPublisher;
    }

    /**
     --repeated request with the same Idempotency-Key returns the stored payment unchanged.
     --booking that already has a SUCCESS payment is rejected; 
     --booking with only FAILED payments may pay again
     */
    public Payment pay(String idempotencyKey, PaymentRequest request) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey)
                .map(existing -> requireSameRequest(existing, request))
                .orElseGet(() -> process(idempotencyKey, request));
    }

    public Payment getById(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("No payment found with ID " + paymentId));
    }

    public List<Payment> getByBookingReference(String bookingReference) {
        List<Payment> payments = paymentRepository.findByBookingReferenceOrderByCreatedAtAsc(bookingReference);
        if (payments.isEmpty()) {
            throw new PaymentNotFoundException("No payment found for booking " + bookingReference);
        }
        return payments;
    }

    public List<Payment> getAll() {
        return paymentRepository.findAllByOrderByCreatedAtDesc();
    }

    private Payment requireSameRequest(Payment existing, PaymentRequest request) {
        boolean same = existing.getBookingReference().equals(request.bookingReference())
                && existing.getAmount().compareTo(request.amount()) == 0
                && existing.getPaymentType() == request.paymentType();
        if (!same) {
            throw new IdempotencyKeyReuseException();
        }
        return existing;
    }

    private Payment process(String idempotencyKey, PaymentRequest request) {
        if (paymentRepository.existsByBookingReferenceAndStatus(request.bookingReference(), PaymentStatus.SUCCESS)) {
            throw new BookingAlreadyPaidException(request.bookingReference());
        }

        GatewayResult result = paymentGateway.charge(request);
        Payment payment = paymentRepository.save(new Payment(
                newPaymentId(),
                idempotencyKey,
                request.bookingReference(),
                request.amount(),
                request.paymentType(),
                result.approved() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED,
                result.transactionReference(),
                result.declineReason()));

        PaymentEvent event = PaymentEvent.of(payment, request);
        try {
            if (result.approved()) {
                eventPublisher.publishSucceeded(event);
            } else {
                eventPublisher.publishFailed(event);
            }
        } catch (Exception e) {
            //consider to add log.error("Failed to publish Kafka event", e);
            System.err.println("WARNING: Payment saved but failed to send Kafka event: " + e.getMessage());
        }
        return payment;
    }

    private static String newPaymentId() {
        return "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}