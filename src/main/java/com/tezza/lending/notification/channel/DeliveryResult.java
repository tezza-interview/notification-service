package com.tezza.lending.notification.channel;

public record DeliveryResult(boolean success, String failureReason) {

    public static DeliveryResult ok() {
        return new DeliveryResult(true, null);
    }

    public static DeliveryResult failed(String reason) {
        return new DeliveryResult(false, reason);
    }
}