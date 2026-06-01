package com.ticketmaster.event.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.event.dto.*;
import com.ticketmaster.event.entity.*;
import com.ticketmaster.event.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepo;
    private final VenueRepository venueRepo;

    @Transactional
    public EventResponse createEvent(UUID organiserId, String organiserEmail, EventRequest req) {
        venueRepo.findById(req.venueId()).orElseThrow(() ->
                new BusinessException("VENUE_NOT_FOUND", "Venue not found", HttpStatus.NOT_FOUND));
        if (req.endsAt().isBefore(req.startsAt())) {
            throw new BusinessException("INVALID_EVENT_TIME", "endsAt must be after startsAt", HttpStatus.BAD_REQUEST);
        }
        Event e = eventRepo.save(Event.builder()
                .organiserId(organiserId)
                .organiserEmail(organiserEmail)
                .venueId(req.venueId())
                .title(req.title())
                .category(req.category())
                .startsAt(req.startsAt())
                .endsAt(req.endsAt())
                .status(EventStatus.DRAFT)
                .build());
        return EventResponse.from(e);
    }

    public EventResponse getEvent(UUID eventId) {
        return eventRepo.findById(eventId).map(EventResponse::from).orElseThrow(() ->
                new BusinessException("EVENT_NOT_FOUND", "Event not found", HttpStatus.NOT_FOUND));
    }

    public Page<EventResponse> listPublished(int page, int size) {
        return eventRepo.findByStatus(EventStatus.PUBLISHED, PageRequest.of(page, size))
                .map(EventResponse::from);
    }

    public Event loadOwned(UUID eventId, UUID organiserId) {
        Event e = eventRepo.findById(eventId).orElseThrow(() ->
                new BusinessException("EVENT_NOT_FOUND", "Event not found", HttpStatus.NOT_FOUND));
        if (!e.getOrganiserId().equals(organiserId)) {
            throw new BusinessException("FORBIDDEN", "You don't own this event", HttpStatus.FORBIDDEN);
        }
        return e;
    }
}