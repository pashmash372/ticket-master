package com.ticketmaster.booking.controller;

import com.ticketmaster.booking.dto.TicketResponse;
import com.ticketmaster.booking.service.BookingQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TicketController {

    private final BookingQueryService query;

    @GetMapping("/bookings/{bookingId}/tickets")
    public ResponseEntity<List<TicketResponse>> tickets(
            @AuthenticationPrincipal UUID userId, @PathVariable UUID bookingId) {
        return ResponseEntity.ok(query.ticketsForBooking(userId, bookingId));
    }

    /** Open endpoint for gate scanning. In production: gate-agent JWT + audit log. */
    @GetMapping("/tickets/scan/{ticketCode}")
    public ResponseEntity<TicketResponse> scan(@PathVariable String ticketCode) {
        return ResponseEntity.ok(query.scan(ticketCode));
    }
}