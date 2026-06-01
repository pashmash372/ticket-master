package com.ticketmaster.allocation.controller;

import com.ticketmaster.allocation.dto.*;
import com.ticketmaster.allocation.repository.EventSeatRepository;
import com.ticketmaster.allocation.service.IdempotencyService;
import com.ticketmaster.allocation.service.SeatLockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/seats")
@RequiredArgsConstructor
public class InternalSeatController {

    private final SeatLockService lockService;
    private final IdempotencyService idempotency;
    private final EventSeatRepository seatRepo;        // ← NEW FIELD

    @PostMapping("/{eventId}/locks")
    public ResponseEntity<LockResponse> lock(
            @PathVariable UUID eventId,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody @Valid LockRequest req) {
        LockResponse r = idempotency.runIdempotent(key, "LOCK", req, LockResponse.class,
                () -> lockService.lock(eventId, req));
        return ResponseEntity.ok(r);
    }

    @PostMapping("/confirm")
    public ResponseEntity<Map> confirm(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody @Valid ConfirmRequest req) {
        Map r = idempotency.runIdempotent(key, "CONFIRM", req, Map.class,
                () -> lockService.confirm(req));
        return ResponseEntity.ok(r);
    }

    @PostMapping("/release")
    public ResponseEntity<Map> release(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody @Valid ReleaseRequest req) {
        Map r = idempotency.runIdempotent(key, "RELEASE", req, Map.class,
                () -> lockService.release(req));
        return ResponseEntity.ok(r);
    }

    // ===== NEW ENDPOINT BELOW =====
    @GetMapping("/by-booking/{bookingId}")
    public ResponseEntity<List<SeatAvailabilityResponse>> byBooking(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(
                seatRepo.findByBookingId(bookingId).stream()
                        .map(SeatAvailabilityResponse::from)
                        .toList()
        );
    }
}