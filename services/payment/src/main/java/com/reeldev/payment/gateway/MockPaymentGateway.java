package com.reeldev.payment.gateway;

import com.reeldev.payment.dto.PaymentRequest;
import com.reeldev.payment.model.PaymentType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Stand-in for a real payment provider.
 * A card ending in 0002 is declined (the checkout demo mode uses the same rule);
 * every other payment is approved.
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    private static final String DECLINED_CARD_LAST4 = "0002";

    @Override
    public GatewayResult charge(PaymentRequest request) {
        if (request.paymentType() == PaymentType.CARD && DECLINED_CARD_LAST4.equals(request.cardLast4())) {
            return GatewayResult.decline("Card declined");
        }
        return GatewayResult.approve(newTransactionReference());
    }

    private static String newTransactionReference() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "TXN-" + date + "-" + suffix;
    }
}