package com.tezza.lending.notification.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedPushAdapter implements NotificationChannelAdapter {

    private static final Logger log = LoggerFactory.getLogger(SimulatedPushAdapter.class);

    @Override
    public String channel() {
        return "PUSH";
    }

    @Override
    public DeliveryResult send(String recipient, String subject, String message) {
        log.info("SIMULATED PUSH to={} title={} body={}", recipient, subject, message);
        return DeliveryResult.ok();
    }
}