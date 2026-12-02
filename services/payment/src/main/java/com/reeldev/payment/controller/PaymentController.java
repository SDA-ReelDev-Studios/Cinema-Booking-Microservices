package com.reeldev.payment.controller;

import com.reeldev.payment.dto.PaymentRequest;
import com.reeldev.payment.dto.PaymentResponse;
import com.reeldev.payment.model.Payment;
import com.reeldev.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@RequestHeader("Idempotency-Key") String idempotencyKey,
                               @Valid @RequestBody PaymentRequest request) {
        return PaymentResponse.from(paymentService.pay(idempotencyKey, request));
    }

    @GetMapping
    public List<PaymentResponse> getAll() {
        return toResponses(paymentService.getAll());
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getById(@PathVariable String paymentId) {
        return PaymentResponse.from(paymentService.getById(paymentId));
    }

    @GetMapping("/booking/{bookingReference}")
    public List<PaymentResponse> getByBookingReference(@PathVariable String bookingReference) {
        return toResponses(paymentService.getByBookingReference(bookingReference));
    }

    private static List<PaymentResponse> toResponses(List<Payment> payments) {
        return payments.stream().map(PaymentResponse::from).toList();
    }
}