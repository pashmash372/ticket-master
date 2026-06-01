package com.ticketmaster.event.controller;

import com.ticketmaster.event.config.JwtAuthFilter.AuthUser;
import com.ticketmaster.event.dto.*;
import com.ticketmaster.event.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/organiser/events")
@RequiredArgsConstructor
public class OrganiserEventController {

    private final EventService eventService;
    private final PricingService pricingService;
    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @AuthenticationPrincipal AuthUser u, @RequestBody @Valid EventRequest req) {
        return ResponseEntity.ok(eventService.createEvent(u.id(), u.email(), req));
    }

    @PostMapping("/{eventId}/pricing")
    public ResponseEntity<Map<String, String>> setPricing(
            @AuthenticationPrincipal AuthUser u,
            @PathVariable UUID eventId, @RequestBody @Valid PricingRequest req) {
        pricingService.setPricing(u.id(), eventId, req);
        return ResponseEntity.ok(Map.of("status", "pricing_set"));
    }

    @PostMapping("/{eventId}/inventory/init")
    public ResponseEntity<Map<String, Object>> initInventory(
            @AuthenticationPrincipal AuthUser u, @PathVariable UUID eventId) {
        int count = inventoryService.initInventory(u.id(), eventId);
        return ResponseEntity.ok(Map.of("status", "inventory_initialized", "seatCount", count));
    }

    @PostMapping("/{eventId}/publish")
    public ResponseEntity<Map<String, String>> publish(
            @AuthenticationPrincipal AuthUser u, @PathVariable UUID eventId) {
        inventoryService.publishEvent(u.id(), eventId);
        return ResponseEntity.ok(Map.of("status", "published"));
    }
}