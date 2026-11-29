package com.reeldev.payment.gateway;

public record GatewayResult(boolean approved, String transactionReference, String declineReason) {

    public static GatewayResult approve(String transactionReference) {
        return new GatewayResult(true, transactionReference, null);
    }

    public static GatewayResult decline(String reason) {
        return new GatewayResult(false, null, reason);
    }
}