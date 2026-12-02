package com.reeldev.payment.kafka;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentEventSerializationTest {

    @Test
    void paymentEventJsonMustContainUserId() throws Exception {
        PaymentEvent event = new PaymentEvent(
                "BK-KAFKA-TEST-001",
                1L,
                "PAY-TEST-001",
                new BigDecimal("30.00"),
                com.reeldev.payment.model.PaymentType.CARD,
                "TXN-TEST-001",
                null,
                "test@example.com",
                "+60123456789",
                Instant.parse("2026-12-02T04:00:00Z")
        );

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(event);

        System.out.println("Payment Event JSON: " + json);

        assertTrue(json.contains("\"userId\":1"),
                "Payment event must contain userId");
    }
}
