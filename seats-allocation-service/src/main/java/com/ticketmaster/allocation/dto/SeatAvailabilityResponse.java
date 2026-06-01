package com.ticketmaster.allocation.dto;

import com.ticketmaster.allocation.entity.EventSeat;

import java.util.UUID;

public record SeatAvailabilityResponse(
        UUID eventSeatId,
        UUID venueSeatId,
        UUID sectionId,
        long priceCents,
        String currency,
        String status
) {
    public static SeatAvailabilityResponse from(EventSeat s) {
        return new SeatAvailabilityResponse(
                s.getId(), s.getVenueSeatId(), s.getSectionId(),
                s.getPriceCents(), s.getCurrency(), s.getStatus().name());
    }
}