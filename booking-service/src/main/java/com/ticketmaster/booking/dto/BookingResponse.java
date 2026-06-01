package com.ticketmaster.booking.dto;

import com.ticketmaster.booking.entity.Booking;
import java.time.OffsetDateTime;
import java.util.UUID;

public record BookingResponse(
        UUID id, UUID userId, UUID eventId, UUID paymentId,
        String status, long totalAmountMinor, String currency,
        OffsetDateTime createdAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getUserId(), b.getEventId(), b.getPaymentId(),
                b.getStatus().name(), b.getTotalAmountMinor(), b.getCurrency(), b.getCreatedAt());
    }
}