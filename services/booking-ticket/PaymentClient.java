
package com.reeldev.booking_ticket.client;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(
            @Value("${payment.service.url:http://localhost:8086}")
            String paymentServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(paymentServiceUrl)
                .build();
    }

    public PaymentResponse makePayment(
            String bookingReference,
            Long userId,
            BigDecimal amount,
            String paymentType,
            String customerEmail,
            String customerPhone,
            String cardLast4) {

        PaymentRequest request = new PaymentRequest(
                bookingReference,
                userId,
                amount,
                paymentType,
                customerEmail,
                customerPhone,
                cardLast4
        );

        return restClient.post()
                .uri("/api/payments")
                .header(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE)
                .header(
                        "Idempotency-Key",
                        "booking-" + bookingReference)
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public record PaymentRequest(
            String bookingReference,
            Long userId,
            BigDecimal amount,
            String paymentType,
            String customerEmail,
            String customerPhone,
            String cardLast4) {
    }

    public record PaymentResponse(
            String paymentId,
            String bookingReference,
            BigDecimal amount,
            String paymentType,
            String status,
            String transactionReference,
            String message,
            Instant createdAt) {
    }
}
