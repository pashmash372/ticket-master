package com.ticketmaster.booking.controller;

import com.ticketmaster.booking.dto.BookingResponse;
import com.ticketmaster.booking.service.BookingQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingQueryService query;

    @GetMapping
    public ResponseEntity<Page<BookingResponse>> list(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(query.listForUser(userId, page, size));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> get(
            @AuthenticationPrincipal UUID userId, @PathVariable UUID bookingId) {
        return ResponseEntity.ok(query.get(userId, bookingId));
    }
}