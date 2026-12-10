package com.tezza.lending.notification.service;

import com.tezza.lending.notification.domain.CustomerCommunicationPreference;
import com.tezza.lending.notification.repository.CustomerCommunicationPreferenceRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunicationPreferenceService {

    private final CustomerCommunicationPreferenceRepository repository;

    public CommunicationPreferenceService(CustomerCommunicationPreferenceRepository repository) {
        this.repository = repository;
    }

    public CustomerCommunicationPreference getOrDefaults(UUID customerId) {
        return repository.findById(customerId).orElseGet(() -> defaultsFor(customerId));
    }

    @Transactional
    public CustomerCommunicationPreference upsert(UUID customerId, PreferenceUpdate update) {
        CustomerCommunicationPreference pref = repository.findById(customerId).orElseGet(() -> {
            CustomerCommunicationPreference created = new CustomerCommunicationPreference();
            created.setCustomerId(customerId);
            return created;
        });
        if (update.emailEnabled() != null) {
            pref.setEmailEnabled(update.emailEnabled());
        }
        if (update.smsEnabled() != null) {
            pref.setSmsEnabled(update.smsEnabled());
        }
        if (update.pushEnabled() != null) {
            pref.setPushEnabled(update.pushEnabled());
        }
        if (update.preferredChannel() != null) {
            pref.setPreferredChannel(update.preferredChannel());
        }
        return repository.save(pref);
    }

    private static CustomerCommunicationPreference defaultsFor(UUID customerId) {
        CustomerCommunicationPreference pref = new CustomerCommunicationPreference();
        pref.setCustomerId(customerId);
        return pref;
    }

    public record PreferenceUpdate(Boolean emailEnabled, Boolean smsEnabled, Boolean pushEnabled, String preferredChannel) {
    }
}