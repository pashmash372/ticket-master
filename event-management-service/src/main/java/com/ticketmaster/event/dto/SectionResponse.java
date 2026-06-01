package com.ticketmaster.event.dto;

import com.ticketmaster.event.entity.VenueSection;
import java.util.UUID;

public record SectionResponse(UUID id, UUID venueId, String name, Integer sortOrder) {
    public static SectionResponse from(VenueSection s) {
        return new SectionResponse(s.getId(), s.getVenueId(), s.getName(), s.getSortOrder());
    }
}