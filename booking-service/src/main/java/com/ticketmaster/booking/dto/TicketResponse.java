package com.ticketmaster.booking.dto;

import com.ticketmaster.booking.entity.Ticket;

import java.util.UUID;

public record TicketResponse(
        UUID id, UUID bookingId, String ticketNumber,
        String ticketCode, String status
) {
    public static TicketResponse from(Ticket t) {
        return new TicketResponse(t.getId(), t.getBookingId(),
                t.getTicketNumber(), t.getTicketCode(), t.getStatus().name());
    }
}