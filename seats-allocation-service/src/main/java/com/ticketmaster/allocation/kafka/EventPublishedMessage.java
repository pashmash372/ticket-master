package com.ticketmaster.allocation.kafka;

import java.util.List;
import java.util.UUID;

public record EventPublishedMessage(
        UUID eventId,
        UUID venueId,
        String title,
        List<SeatInventory> seats
) {
    public record SeatInventory(
            UUID venueSeatId,
            UUID sectionId,
            long priceCents,
            String currency
    ) {}
}