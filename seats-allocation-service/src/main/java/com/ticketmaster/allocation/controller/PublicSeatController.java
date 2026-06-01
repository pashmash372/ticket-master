package com.ticketmaster.allocation.controller;

import com.ticketmaster.allocation.dto.SeatAvailabilityResponse;
import com.ticketmaster.allocation.service.SeatAvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class PublicSeatController {

    private final SeatAvailabilityService availability;

    @GetMapping("/{eventId}/seats")
    public ResponseEntity<List<SeatAvailabilityResponse>> getSeats(@PathVariable UUID eventId) {
        return ResponseEntity.ok(availability.listSeats(eventId));
    }
}