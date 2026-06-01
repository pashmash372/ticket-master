package com.ticketmaster.event.repository;

import com.ticketmaster.event.entity.EventSectionPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventSectionPricingRepository extends JpaRepository<EventSectionPricing, UUID> {
    List<EventSectionPricing> findByEventId(UUID eventId);
    Optional<EventSectionPricing> findByEventIdAndSectionId(UUID eventId, UUID sectionId);
}