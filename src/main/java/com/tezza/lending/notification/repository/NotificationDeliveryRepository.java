package com.tezza.lending.notification.repository;

import com.tezza.lending.notification.domain.NotificationDelivery;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, UUID> {

    List<NotificationDelivery> findTop100ByOrderByCreatedAtDesc();

    List<NotificationDelivery> findByStatusAndAttemptCountLessThan(String status, int attemptCount);
}