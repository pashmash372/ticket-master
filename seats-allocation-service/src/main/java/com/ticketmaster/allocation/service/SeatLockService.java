package com.ticketmaster.allocation.service;

import com.ticketmaster.allocation.dto.*;
import com.ticketmaster.allocation.entity.EventSeat;
import com.ticketmaster.allocation.entity.SeatStatus;
import com.ticketmaster.allocation.repository.EventSeatRepository;
import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SeatLockService {

    private final EventSeatRepository seatRepo;

    @Value("${app.lock.default-ttl-seconds}")
    private int defaultTtlSeconds;

    @Transactional
    public LockResponse lock(UUID eventId, LockRequest req) {
        if (req.venueSeatIds().isEmpty()) {
            throw new BusinessException("EMPTY_SELECTION", "No seats selected", HttpStatus.BAD_REQUEST);
        }
        // Pessimistic lock the rows for this checkout
        List<EventSeat> rows = seatRepo.lockRows(eventId, req.venueSeatIds());
        if (rows.size() != req.venueSeatIds().size()) {
            throw new BusinessException("SEAT_NOT_FOUND",
                    "One or more seats not found for event", HttpStatus.NOT_FOUND);
        }
        OffsetDateTime now = OffsetDateTime.now();
        int ttl = (req.ttlSecondsOverride() != null && req.ttlSecondsOverride() > 0)
                ? req.ttlSecondsOverride() : defaultTtlSeconds;
        OffsetDateTime expiresAt = now.plusSeconds(ttl);
        UUID lockId = UUID.randomUUID();

        long total = 0;
        String currency = null;
        List<LockResponse.LockedSeat> locked = new ArrayList<>();

        for (EventSeat s : rows) {
            // Auto-recover expired locks
            if (s.getStatus() == SeatStatus.LOCKED
                    && s.getLockExpiresAt() != null
                    && s.getLockExpiresAt().isBefore(now)) {
                s.setStatus(SeatStatus.AVAILABLE);
                s.setLockedBy(null); s.setLockId(null); s.setLockExpiresAt(null);
            }
            if (s.getStatus() != SeatStatus.AVAILABLE) {
                throw new BusinessException("SEAT_NOT_AVAILABLE",
                        "Seat " + s.getVenueSeatId() + " is " + s.getStatus(), HttpStatus.CONFLICT);
            }
            s.setStatus(SeatStatus.LOCKED);
            s.setLockedBy(req.userId());
            s.setLockId(lockId);
            s.setLockExpiresAt(expiresAt);
            total += s.getPriceCents();
            currency = s.getCurrency();
            locked.add(new LockResponse.LockedSeat(s.getId(), s.getVenueSeatId(), s.getSectionId(), s.getPriceCents()));
        }
        seatRepo.saveAll(rows);

        return new LockResponse(lockId, eventId, req.userId(), locked, expiresAt, total, currency);
    }

    @Transactional
    public Map<String, Object> confirm(ConfirmRequest req) {
        List<EventSeat> rows = seatRepo.findByLockId(req.lockId());
        if (rows.isEmpty()) {
            throw new BusinessException("LOCK_NOT_FOUND", "Lock not found or already released",
                    HttpStatus.NOT_FOUND);
        }
        OffsetDateTime now = OffsetDateTime.now();
        for (EventSeat s : rows) {
            if (s.getStatus() != SeatStatus.LOCKED) {
                throw new BusinessException("SEAT_NOT_LOCKED",
                        "Seat " + s.getVenueSeatId() + " is " + s.getStatus(), HttpStatus.CONFLICT);
            }
            if (s.getLockExpiresAt() != null && s.getLockExpiresAt().isBefore(now)) {
                throw new BusinessException("LOCK_EXPIRED",
                        "Lock expired before confirmation", HttpStatus.CONFLICT);
            }
            s.setStatus(SeatStatus.BOOKED);
            s.setBookingId(req.bookingId());
            s.setLockExpiresAt(null);
        }
        seatRepo.saveAll(rows);
        return Map.of("status", "confirmed", "seatCount", rows.size(), "bookingId", req.bookingId());
    }

    @Transactional
    public Map<String, Object> release(ReleaseRequest req) {
        List<EventSeat> rows = seatRepo.findByLockId(req.lockId());
        if (rows.isEmpty()) {
            // Already released or never existed — treat as success for idempotency
            return Map.of("status", "released", "seatCount", 0);
        }
        for (EventSeat s : rows) {
            if (s.getStatus() == SeatStatus.BOOKED) {
                throw new BusinessException("SEAT_ALREADY_BOOKED",
                        "Cannot release booked seat", HttpStatus.CONFLICT);
            }
            s.setStatus(SeatStatus.AVAILABLE);
            s.setLockedBy(null); s.setLockId(null); s.setLockExpiresAt(null);
        }
        seatRepo.saveAll(rows);
        return Map.of("status", "released", "seatCount", rows.size());
    }
}