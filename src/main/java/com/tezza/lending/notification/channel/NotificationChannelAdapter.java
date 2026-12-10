package com.tezza.lending.notification.channel;

public interface NotificationChannelAdapter {

    String channel();

    DeliveryResult send(String recipient, String subject, String message);
}