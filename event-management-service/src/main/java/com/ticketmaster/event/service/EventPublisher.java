package com.ticketmaster.event.service;

import com.ticketmaster.event.kafka.EventPublishedMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.event-published}")
    private String topic;

    public void publish(EventPublishedMessage message) {
        kafkaTemplate.send(topic, message.eventId().toString(), message);
        log.info("Published event.published.v1 for eventId={} with {} seats",
                message.eventId(), message.seats().size());
    }
}