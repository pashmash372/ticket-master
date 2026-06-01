package com.ticketmaster.event.dto;

import com.ticketmaster.event.entity.Event;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EventResponse(
        UUID id, UUID organiserId, UUID venueId, String title, String category,
        String status, OffsetDateTime startsAt, OffsetDateTime endsAt
) {
    public static EventResponse from(Event e) {
        return new EventResponse(e.getId(), e.getOrganiserId(), e.getVenueId(),
                e.getTitle(), e.getCategory(), e.getStatus().name(), e.getStartsAt(), e.getEndsAt());
    }
}