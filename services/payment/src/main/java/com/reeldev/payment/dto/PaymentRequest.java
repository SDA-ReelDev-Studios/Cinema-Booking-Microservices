package com.reeldev.payment.dto;

import com.reeldev.payment.model.PaymentType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Fields the checkout page sends that the service does not use (cardholderName, provider) are ignored. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentRequest(
        @NotBlank String bookingReference,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotNull PaymentType paymentType,
        @NotBlank @Email String customerEmail,
        @NotBlank @Pattern(regexp = "\\+?\\d{8,15}") String customerPhone,
        @Pattern(regexp = "\\d{4}") String cardLast4,
        Long userId // optional: lets the notification service know who to notify
) {
}