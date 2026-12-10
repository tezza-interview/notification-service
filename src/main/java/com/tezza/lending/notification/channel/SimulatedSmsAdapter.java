package com.tezza.lending.notification.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedSmsAdapter implements NotificationChannelAdapter {

    private static final Logger log = LoggerFactory.getLogger(SimulatedSmsAdapter.class);

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public DeliveryResult send(String recipient, String subject, String message) {
        log.info("SIMULATED SMS to={} body={}", recipient, message);
        return DeliveryResult.ok();
    }
}