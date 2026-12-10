package com.tezza.lending.notification.service;

import com.tezza.lending.common.events.LoanLifecycleEvent;
import com.tezza.lending.notification.channel.DeliveryResult;
import com.tezza.lending.notification.channel.NotificationChannelAdapter;
import com.tezza.lending.notification.domain.NotificationDelivery;
import com.tezza.lending.notification.domain.NotificationRule;
import com.tezza.lending.notification.domain.NotificationTemplate;
import com.tezza.lending.notification.repository.NotificationDeliveryRepository;
import com.tezza.lending.notification.repository.NotificationRuleRepository;
import com.tezza.lending.notification.repository.NotificationTemplateRepository;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeliveryService {

    private final NotificationRuleRepository ruleRepository;
    private final NotificationTemplateRepository templateRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final TemplateRenderer templateRenderer;
    private final CommunicationPreferenceService preferenceService;
    private final Map<String, NotificationChannelAdapter> adapters;

    public DeliveryService(
            NotificationRuleRepository ruleRepository,
            NotificationTemplateRepository templateRepository,
            NotificationDeliveryRepository deliveryRepository,
            TemplateRenderer templateRenderer,
            CommunicationPreferenceService preferenceService,
            List<NotificationChannelAdapter> adapterList
    ) {
        this.ruleRepository = ruleRepository;
        this.templateRepository = templateRepository;
        this.deliveryRepository = deliveryRepository;
        this.templateRenderer = templateRenderer;
        this.preferenceService = preferenceService;
        this.adapters = adapterList.stream().collect(Collectors.toMap(NotificationChannelAdapter::channel, Function.identity()));
    }

    @Transactional
    public void processEvent(LoanLifecycleEvent event) {
        String eventType = event.eventType().name();
        var preferences = preferenceService.getOrDefaults(event.customerId());
        List<NotificationRule> rules = ruleRepository.findByEventTypeAndEnabledTrue(eventType);
        for (NotificationRule rule : rules) {
            if (!matchesRule(event, rule)) {
                continue;
            }
            if (!preferences.isChannelEnabled(rule.getChannel())) {
                continue;
            }
            NotificationTemplate template = templateRepository.findById(rule.getTemplateId()).orElse(null);
            if (template == null || !template.isActive()) {
                continue;
            }
            deliver(event, rule, template);
        }
    }

    static boolean matchesRule(LoanLifecycleEvent event, NotificationRule rule) {
        if (rule.getProductId() != null && event.productId() != null
                && !rule.getProductId().equals(event.productId())) {
            return false;
        }
        if (rule.getCustomerSegment() != null && !rule.getCustomerSegment().isBlank()) {
            String segment = eventSegment(event);
            if (segment == null || !rule.getCustomerSegment().equalsIgnoreCase(segment)) {
                return false;
            }
        }
        return true;
    }

    private static String eventSegment(LoanLifecycleEvent event) {
        if (event.attributes() == null) {
            return null;
        }
        String segment = event.attributes().get("customerSegment");
        if (segment == null || segment.isBlank()) {
            segment = event.attributes().get("riskClassification");
        }
        return segment;
    }

    private void deliver(LoanLifecycleEvent event, NotificationRule rule, NotificationTemplate template) {
        Map<String, String> vars = new HashMap<>();
        vars.put("customerName", event.customerName() == null ? "" : event.customerName());
        vars.put("loanReference", event.loanReference() == null ? "" : event.loanReference());
        vars.put("amountDue", event.amount() == null ? "" : event.amount().toPlainString());
        vars.put("dueDate", event.dueDate() == null ? "" : event.dueDate().toString());
        if (event.attributes() != null) {
            vars.putAll(event.attributes());
        }

        String message = templateRenderer.render(template.getBodyTemplate(), vars);
        String subject = templateRenderer.render(template.getSubject() == null ? "" : template.getSubject(), vars);
        String recipient = switch (rule.getChannel()) {
            case "SMS", "PUSH" -> event.customerPhone() == null ? "" : event.customerPhone();
            default -> event.customerEmail() == null ? "" : event.customerEmail();
        };

        NotificationChannelAdapter adapter = adapters.get(rule.getChannel());
        NotificationDelivery delivery = new NotificationDelivery();
        delivery.setCustomerId(event.customerId());
        delivery.setEventType(event.eventType().name());
        delivery.setChannel(rule.getChannel());
        delivery.setTemplateId(template.getId());
        delivery.setRecipient(recipient);
        delivery.setSubject(subject);
        delivery.setMessage(message);
        delivery.setEventId(event.eventId());
        delivery.setAttemptCount(1);

        if (adapter == null || recipient.isBlank()) {
            delivery.setStatus("FAILED");
            delivery.setFailureReason("Missing adapter or recipient");
            deliveryRepository.save(delivery);
            return;
        }

        DeliveryResult result = adapter.send(recipient, subject, message);
        if (result.success()) {
            delivery.setStatus("DELIVERED");
            delivery.setDeliveredAt(Instant.now());
        } else {
            delivery.setStatus("FAILED");
            delivery.setFailureReason(result.failureReason());
        }
        deliveryRepository.save(delivery);
    }
}