package com.tezza.lending.notification.service;

import com.tezza.lending.notification.channel.DeliveryResult;
import com.tezza.lending.notification.channel.NotificationChannelAdapter;
import com.tezza.lending.notification.domain.NotificationDelivery;
import com.tezza.lending.notification.repository.NotificationDeliveryRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class NotificationRetryJob {

    private static final Logger log = LoggerFactory.getLogger(NotificationRetryJob.class);

    private final NotificationDeliveryRepository deliveryRepository;
    private final Map<String, NotificationChannelAdapter> adapters;
    private final int maxAttempts;

    public NotificationRetryJob(
            NotificationDeliveryRepository deliveryRepository,
            List<NotificationChannelAdapter> adapterList,
            @Value("${notification.retry.max-attempts:3}") int maxAttempts
    ) {
        this.deliveryRepository = deliveryRepository;
        this.adapters = adapterList.stream().collect(Collectors.toMap(NotificationChannelAdapter::channel, Function.identity()));
        this.maxAttempts = maxAttempts;
    }

    @Scheduled(cron = "${notification.retry.cron:0 */15 * * * *}")
    @Transactional
    public void retryFailedDeliveries() {
        List<NotificationDelivery> failed = deliveryRepository.findByStatusAndAttemptCountLessThan("FAILED", maxAttempts);
        for (NotificationDelivery delivery : failed) {
            NotificationChannelAdapter adapter = adapters.get(delivery.getChannel());
            if (adapter == null) {
                continue;
            }
            delivery.setAttemptCount(delivery.getAttemptCount() + 1);
            DeliveryResult result = adapter.send(delivery.getRecipient(), delivery.getSubject(), delivery.getMessage());
            if (result.success()) {
                delivery.setStatus("DELIVERED");
                delivery.setDeliveredAt(Instant.now());
                delivery.setFailureReason(null);
            } else {
                delivery.setFailureReason(result.failureReason());
                if (delivery.getAttemptCount() >= maxAttempts) {
                    delivery.setStatus("FAILED_PERMANENT");
                }
            }
            deliveryRepository.save(delivery);
            log.info("Retry delivery {} status={}", delivery.getId(), delivery.getStatus());
        }
    }
}