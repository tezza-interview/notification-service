package com.tezza.lending.notification.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedEmailAdapter implements NotificationChannelAdapter {

    private static final Logger log = LoggerFactory.getLogger(SimulatedEmailAdapter.class);

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public DeliveryResult send(String recipient, String subject, String message) {
        log.info("SIMULATED EMAIL to={} subject={} body={}", recipient, subject, message);
        return DeliveryResult.ok();
    }
}