package com.tezza.lending.notification.repository;

import com.tezza.lending.notification.domain.CustomerCommunicationPreference;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerCommunicationPreferenceRepository extends JpaRepository<CustomerCommunicationPreference, UUID> {
}