package com.ticketmaster.allocation.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record LockResponse(
        UUID lockId,
        UUID eventId,
        UUID userId,
        List<LockedSeat> seats,
        OffsetDateTime expiresAt,
        long totalAmountMinor,
        String currency
) {
    public record LockedSeat(UUID eventSeatId, UUID venueSeatId, UUID sectionId, long priceCents) {}
}