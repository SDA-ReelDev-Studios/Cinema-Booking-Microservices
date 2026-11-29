package com.reeldev.payment.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishSucceeded(PaymentEvent event) {
        publish(KafkaTopics.PAYMENT_SUCCEEDED, event);
    }

    public void publishFailed(PaymentEvent event) {
        publish(KafkaTopics.PAYMENT_FAILED, event);
    }

    private void publish(String topic, PaymentEvent event) {
        String payload = objectMapper.writeValueAsString(event);

        kafkaTemplate.send(topic, event.bookingRef(), payload)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to publish to {} for bookingRef={}", topic, event.bookingRef(), error);
                    } else {
                        log.info("Published to {} for bookingRef={}", topic, event.bookingRef());
                    }
                });
    }
}