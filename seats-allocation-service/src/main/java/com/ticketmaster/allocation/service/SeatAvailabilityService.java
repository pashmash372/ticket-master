package com.ticketmaster.allocation.service;

import com.ticketmaster.allocation.dto.SeatAvailabilityResponse;
import com.ticketmaster.allocation.entity.EventSeat;
import com.ticketmaster.allocation.entity.SeatStatus;
import com.ticketmaster.allocation.repository.EventSeatRepository;
import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SeatAvailabilityService {

    private final EventSeatRepository seatRepo;

    @Transactional
    public List<SeatAvailabilityResponse> listSeats(UUID eventId) {
        List<EventSeat> seats = seatRepo.findByEventId(eventId);
        if (seats.isEmpty()) {
            throw new BusinessException("EVENT_INVENTORY_MISSING",
                    "No inventory for event " + eventId, HttpStatus.NOT_FOUND);
        }
        // Lazy expiry: any LOCKED seat past expiry -> flip back to AVAILABLE in this read
        OffsetDateTime now = OffsetDateTime.now();
        boolean changed = false;
        for (EventSeat s : seats) {
            if (s.getStatus() == SeatStatus.LOCKED
                    && s.getLockExpiresAt() != null
                    && s.getLockExpiresAt().isBefore(now)) {
                s.setStatus(SeatStatus.AVAILABLE);
                s.setLockedBy(null); s.setLockId(null); s.setLockExpiresAt(null);
                changed = true;
            }
        }
        if (changed) seatRepo.saveAll(seats);
        return seats.stream().map(SeatAvailabilityResponse::from).toList();
    }
}