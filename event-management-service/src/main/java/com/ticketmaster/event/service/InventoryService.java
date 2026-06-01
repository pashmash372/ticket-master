package com.ticketmaster.event.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.event.entity.*;
import com.ticketmaster.event.kafka.EventPublishedMessage;
import com.ticketmaster.event.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final EventService eventService;
    private final VenueSeatRepository venueSeatRepo;
    private final EventSeatRepository eventSeatRepo;
    private final EventSectionPricingRepository pricingRepo;
    private final EventRepository eventRepo;
    private final EventPublisher eventPublisher;

    @Transactional
    public int initInventory(UUID organiserId, UUID eventId) {
        Event e = eventService.loadOwned(eventId, organiserId);
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException("EVENT_NOT_DRAFT", "Inventory init allowed only in DRAFT", HttpStatus.CONFLICT);
        }
        if (eventSeatRepo.countByEventId(eventId) > 0) {
            throw new BusinessException("INVENTORY_EXISTS", "Inventory already initialized", HttpStatus.CONFLICT);
        }
        List<EventSectionPricing> pricings = pricingRepo.findByEventId(eventId);
        if (pricings.isEmpty()) {
            throw new BusinessException("PRICING_MISSING", "Set pricing before initializing inventory", HttpStatus.CONFLICT);
        }
        Map<UUID, EventSectionPricing> bySection = pricings.stream()
                .collect(Collectors.toMap(EventSectionPricing::getSectionId, p -> p));

        List<VenueSeat> venueSeats = venueSeatRepo.findByVenueId(e.getVenueId());
        if (venueSeats.isEmpty()) {
            throw new BusinessException("VENUE_NO_SEATS", "Venue has no seats", HttpStatus.CONFLICT);
        }

        List<EventSeat> toSave = new ArrayList<>();
        for (VenueSeat vs : venueSeats) {
            EventSectionPricing p = bySection.get(vs.getSectionId());
            if (p == null) {
                throw new BusinessException("PRICING_INCOMPLETE",
                        "No pricing for section " + vs.getSectionId(), HttpStatus.CONFLICT);
            }
            toSave.add(EventSeat.builder()
                    .eventId(eventId)
                    .venueSeatId(vs.getId())
                    .sectionId(vs.getSectionId())
                    .priceCents(p.getPriceCents())
                    .currency(p.getCurrency())
                    .build());
        }
        eventSeatRepo.saveAll(toSave);
        return toSave.size();
    }

    @Transactional
    public void publishEvent(UUID organiserId, UUID eventId) {
        Event e = eventService.loadOwned(eventId, organiserId);
        if (e.getStatus() == EventStatus.PUBLISHED) {
            throw new BusinessException("ALREADY_PUBLISHED", "Event already published", HttpStatus.CONFLICT);
        }
        if (e.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessException("EVENT_CANCELLED", "Cannot publish a cancelled event", HttpStatus.CONFLICT);
        }
        List<EventSeat> seats = eventSeatRepo.findByEventId(eventId);
        if (seats.isEmpty()) {
            throw new BusinessException("INVENTORY_MISSING", "Initialize inventory before publishing", HttpStatus.CONFLICT);
        }

        e.setStatus(EventStatus.PUBLISHED);
        eventRepo.save(e);

        EventPublishedMessage msg = new EventPublishedMessage(
                e.getId(), e.getVenueId(), e.getTitle(),
                seats.stream().map(s -> new EventPublishedMessage.SeatInventory(
                        s.getVenueSeatId(), s.getSectionId(), s.getPriceCents(), s.getCurrency()
                )).toList()
        );
        eventPublisher.publish(msg);
    }
}