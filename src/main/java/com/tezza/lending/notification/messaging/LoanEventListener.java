package com.tezza.lending.notification.messaging;

import com.tezza.lending.common.events.LoanLifecycleEvent;
import com.tezza.lending.notification.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class LoanEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);

    private final DeliveryService deliveryService;

    public LoanEventListener(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @RabbitListener(queues = "${lending.events.queue}")
    public void onLoanEvent(LoanLifecycleEvent event) {
        log.info("Received event {} for loan {}", event.eventType(), event.loanId());
        deliveryService.processEvent(event);
    }
}