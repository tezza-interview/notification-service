package com.tezza.lending.notification.web;

import com.tezza.lending.common.security.PermissionCodes;
import com.tezza.lending.notification.domain.NotificationDelivery;
import com.tezza.lending.notification.domain.NotificationRule;
import com.tezza.lending.notification.domain.NotificationTemplate;
import com.tezza.lending.notification.domain.CustomerCommunicationPreference;
import com.tezza.lending.notification.repository.NotificationDeliveryRepository;
import com.tezza.lending.notification.repository.NotificationRuleRepository;
import com.tezza.lending.notification.repository.NotificationTemplateRepository;
import com.tezza.lending.notification.service.CommunicationPreferenceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationAdminController {

    private final NotificationTemplateRepository templateRepository;
    private final NotificationRuleRepository ruleRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final CommunicationPreferenceService preferenceService;

    public NotificationAdminController(
            NotificationTemplateRepository templateRepository,
            NotificationRuleRepository ruleRepository,
            NotificationDeliveryRepository deliveryRepository,
            CommunicationPreferenceService preferenceService
    ) {
        this.templateRepository = templateRepository;
        this.ruleRepository = ruleRepository;
        this.deliveryRepository = deliveryRepository;
        this.preferenceService = preferenceService;
    }

    @PostMapping("/templates")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('" + PermissionCodes.NOTIFICATIONS_MANAGE + "')")
    public NotificationTemplate createTemplate(@Valid @RequestBody TemplateRequest request) {
        NotificationTemplate template = new NotificationTemplate();
        template.setCode(request.code());
        template.setName(request.name());
        template.setChannel(request.channel());
        template.setSubject(request.subject());
        template.setBodyTemplate(request.bodyTemplate());
        template.setActive(true);
        return templateRepository.save(template);
    }

    @GetMapping("/templates")
    public List<NotificationTemplate> listTemplates() {
        return templateRepository.findAll();
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.NOTIFICATIONS_MANAGE + "')")
    public NotificationTemplate updateTemplate(@PathVariable("id") UUID id, @Valid @RequestBody TemplateRequest request) {
        NotificationTemplate template = templateRepository.findById(id).orElseThrow();
        template.setName(request.name());
        template.setChannel(request.channel());
        template.setSubject(request.subject());
        template.setBodyTemplate(request.bodyTemplate());
        return templateRepository.save(template);
    }

    @PostMapping("/rules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('" + PermissionCodes.NOTIFICATIONS_MANAGE + "')")
    public NotificationRule createRule(@Valid @RequestBody RuleRequest request) {
        NotificationRule rule = new NotificationRule();
        rule.setName(request.name());
        rule.setEventType(request.eventType());
        rule.setProductId(request.productId());
        rule.setCustomerSegment(request.customerSegment());
        rule.setChannel(request.channel());
        rule.setTemplateId(request.templateId());
        rule.setEnabled(true);
        return ruleRepository.save(rule);
    }

    @GetMapping("/rules")
    public List<NotificationRule> listRules() {
        return ruleRepository.findAll();
    }

    @GetMapping("/history")
    public List<NotificationDelivery> history() {
        return deliveryRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @GetMapping("/preferences/{customerId}")
    public CustomerCommunicationPreference getPreferences(@PathVariable("customerId") UUID customerId) {
        return preferenceService.getOrDefaults(customerId);
    }

    @PutMapping("/preferences/{customerId}")
    @PreAuthorize("hasAuthority('" + PermissionCodes.NOTIFICATIONS_MANAGE + "')")
    public CustomerCommunicationPreference updatePreferences(
            @PathVariable("customerId") UUID customerId,
            @Valid @RequestBody PreferenceRequest request
    ) {
        return preferenceService.upsert(
                customerId,
                new CommunicationPreferenceService.PreferenceUpdate(
                        request.emailEnabled(),
                        request.smsEnabled(),
                        request.pushEnabled(),
                        request.preferredChannel()
                )
        );
    }

    public record TemplateRequest(
            @NotBlank String code,
            @NotBlank String name,
            @NotBlank String channel,
            String subject,
            @NotBlank String bodyTemplate
    ) {
    }

    public record RuleRequest(
            @NotBlank String name,
            @NotBlank String eventType,
            UUID productId,
            String customerSegment,
            @NotBlank String channel,
            UUID templateId
    ) {
    }

    public record PreferenceRequest(
            Boolean emailEnabled,
            Boolean smsEnabled,
            Boolean pushEnabled,
            String preferredChannel
    ) {
    }
}