package com.tezza.lending.notification.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tezza.lending.common.events.LoanEventType;
import com.tezza.lending.common.events.LoanLifecycleEvent;
import com.tezza.lending.notification.domain.NotificationRule;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeliveryServiceTest {

    @Test
    void matchesRule_whenSegmentMatches() {
        NotificationRule rule = new NotificationRule();
        rule.setCustomerSegment("HIGH");
        LoanLifecycleEvent event = eventWithSegment("HIGH");
        assertTrue(DeliveryService.matchesRule(event, rule));
    }

    @Test
    void matchesRule_whenSegmentDiffers() {
        NotificationRule rule = new NotificationRule();
        rule.setCustomerSegment("LOW");
        LoanLifecycleEvent event = eventWithSegment("HIGH");
        assertFalse(DeliveryService.matchesRule(event, rule));
    }

    @Test
    void matchesRule_whenSegmentWildcard() {
        NotificationRule rule = new NotificationRule();
        rule.setCustomerSegment(null);
        LoanLifecycleEvent event = eventWithSegment("MEDIUM");
        assertTrue(DeliveryService.matchesRule(event, rule));
    }

    private static LoanLifecycleEvent eventWithSegment(String segment) {
        return LoanLifecycleEvent.of(
                LoanEventType.LOAN_CREATED,
                UUID.randomUUID(),
                "LN-1",
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Jane Doe",
                "jane@example.com",
                "+1000",
                BigDecimal.TEN,
                null,
                Map.of("customerSegment", segment)
        );
    }
}