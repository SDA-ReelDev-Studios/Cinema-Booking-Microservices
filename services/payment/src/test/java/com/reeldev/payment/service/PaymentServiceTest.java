package com.reeldev.payment.service;

import com.reeldev.payment.dto.PaymentRequest;
import com.reeldev.payment.exception.BookingAlreadyPaidException;
import com.reeldev.payment.exception.IdempotencyKeyReuseException;
import com.reeldev.payment.gateway.GatewayResult;
import com.reeldev.payment.gateway.PaymentGateway;
import com.reeldev.payment.kafka.PaymentEventPublisher;
import com.reeldev.payment.model.Payment;
import com.reeldev.payment.model.PaymentStatus;
import com.reeldev.payment.model.PaymentType;
import com.reeldev.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private PaymentEventPublisher eventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PaymentRequest(
                "BKG-12345",
                new BigDecimal("500.00"),
                PaymentType.CARD,
                "test@example.com",
                "0123456789",
                "1234",
                1L
        );
    }

    @Test
    void pay_WhenSuccessful_ShouldSaveAndPublishSucceeded() {
        // Arrange
        when(paymentRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());
        when(paymentRepository.existsByBookingReferenceAndStatus(anyString(), eq(PaymentStatus.SUCCESS))).thenReturn(false);
        
        GatewayResult successResult = new GatewayResult(true, "TXN-123", null);
        when(paymentGateway.charge(any())).thenReturn(successResult);
        
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Payment result = paymentService.pay("key-001", validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(PaymentStatus.SUCCESS, result.getStatus());
        assertEquals("BKG-12345", result.getBookingReference());
        
        // verify event for strage and sending are called
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(eventPublisher, times(1)).publishSucceeded(any());
        verify(eventPublisher, never()).publishFailed(any());
    }

    @Test
    void pay_WhenGatewayDeclines_ShouldSaveAndPublishFailed() {
        // Arrange
        when(paymentRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());
        when(paymentRepository.existsByBookingReferenceAndStatus(anyString(), eq(PaymentStatus.SUCCESS))).thenReturn(false);
        
        GatewayResult failResult = new GatewayResult(false, "TXN-456", "Card declined");
        when(paymentGateway.charge(any())).thenReturn(failResult);
        
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Payment result = paymentService.pay("key-002", validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(PaymentStatus.FAILED, result.getStatus());
        
        verify(eventPublisher, times(1)).publishFailed(any());
        verify(eventPublisher, never()).publishSucceeded(any());
    }

    @Test
    void pay_WhenBookingAlreadyPaid_ShouldThrowException() {
        // Arrange
        when(paymentRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());
        when(paymentRepository.existsByBookingReferenceAndStatus(anyString(), eq(PaymentStatus.SUCCESS))).thenReturn(true);

        // Act & Assert
        assertThrows(BookingAlreadyPaidException.class, () -> paymentService.pay("key-003", validRequest));
        
        // verify gateway and storage are not called
        verify(paymentGateway, never()).charge(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void pay_WhenIdempotencyKeyExistsWithSameRequest_ShouldReturnExisting() {
        // Arrange
        Payment existingPayment = new Payment(
                "PAY-EXISTING", "key-004", "BKG-12345", new BigDecimal("500.00"),
                PaymentType.CARD, PaymentStatus.SUCCESS, "TXN-789", null
        );
        when(paymentRepository.findByIdempotencyKey("key-004")).thenReturn(Optional.of(existingPayment));

        // Act
        Payment result = paymentService.pay("key-004", validRequest);

        // Assert
        assertNotNull(result);
        assertEquals("PAY-EXISTING", result.getPaymentId());
        
        // verify gateway and storage are not called
        verify(paymentGateway, never()).charge(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void pay_WhenIdempotencyKeyExistsWithDifferentRequest_ShouldThrowException() {
        // Arrange
        Payment existingPayment = new Payment(
                "PAY-EXISTING", "key-005", "BKG-12345", new BigDecimal("500.00"),
                PaymentType.CARD, PaymentStatus.SUCCESS, "TXN-789", null
        );
        when(paymentRepository.findByIdempotencyKey("key-005")).thenReturn(Optional.of(existingPayment));

        // request with diff amount
        PaymentRequest differentRequest = new PaymentRequest(
                "BKG-12345",
                new BigDecimal("600.00"), // diff amount
                PaymentType.CARD,
                "test@example.com",
                "0123456789",
                "1234",
                1L
        );

        // Act & Assert
        assertThrows(IdempotencyKeyReuseException.class, () -> paymentService.pay("key-005", differentRequest));
    }
}