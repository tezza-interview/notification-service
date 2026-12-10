package com.tezza.lending.notification.repository;

import com.tezza.lending.notification.domain.NotificationRule;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRuleRepository extends JpaRepository<NotificationRule, UUID> {

    List<NotificationRule> findByEventTypeAndEnabledTrue(String eventType);
}