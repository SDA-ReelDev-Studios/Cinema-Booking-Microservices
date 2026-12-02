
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

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentRequest(
        @NotBlank String bookingReference,
        Long userId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2)
        BigDecimal amount,
        @NotNull PaymentType paymentType,
        @NotBlank @Email String customerEmail,
        @NotBlank @Pattern(regexp = "\\+?\\d{8,15}")
        String customerPhone,
        @Pattern(regexp = "\\d{4}")
        String cardLast4
) {
}
