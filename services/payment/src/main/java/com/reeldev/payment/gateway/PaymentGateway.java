package com.reeldev.payment.gateway;

import com.reeldev.payment.dto.PaymentRequest;

public interface PaymentGateway {

    GatewayResult charge(PaymentRequest request);
}