package com.ticketmaster.event.controller;

import com.ticketmaster.event.dto.*;
import com.ticketmaster.event.service.VenueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    @PostMapping
    public ResponseEntity<VenueResponse> create(@RequestBody @Valid VenueRequest req) {
        return ResponseEntity.ok(venueService.createVenue(req));
    }

    @GetMapping
    public ResponseEntity<List<VenueResponse>> list() {
        return ResponseEntity.ok(venueService.listVenues());
    }

    @PostMapping("/{venueId}/sections")
    public ResponseEntity<SectionResponse> createSection(
            @PathVariable UUID venueId, @RequestBody @Valid SectionRequest req) {
        return ResponseEntity.ok(venueService.createSection(venueId, req));
    }

    @PostMapping("/{venueId}/sections/{sectionId}/seats/generate")
    public ResponseEntity<Map<String, Object>> generateSeats(
            @PathVariable UUID venueId, @PathVariable UUID sectionId,
            @RequestBody @Valid SeatGenerationRequest req) {
        List<String> codes = venueService.generateSeats(venueId, sectionId, req);
        return ResponseEntity.ok(Map.of("count", codes.size(), "seatCodes", codes));
    }
}