package com.ticketmaster.allocation.kafka;

import com.ticketmaster.allocation.service.InventoryProvisioner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublishedConsumer {

    private final InventoryProvisioner provisioner;

    @KafkaListener(topics = "${app.kafka.topics.event-published}",
                   groupId = "${spring.kafka.consumer.group-id}")
    public void onEventPublished(EventPublishedMessage msg) {
        log.info("Received event.published.v1 for eventId={} seats={}",
                msg.eventId(), msg.seats().size());
        try {
            provisioner.provision(msg);
        } catch (Exception e) {
            log.error("Failed to provision inventory for event {}", msg.eventId(), e);
            throw e; // let Kafka retry
        }
    }
}