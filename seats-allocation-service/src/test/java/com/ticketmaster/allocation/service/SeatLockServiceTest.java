package com.ticketmaster.allocation.service;

import com.ticketmaster.allocation.dto.ConfirmRequest;
import com.ticketmaster.allocation.dto.LockRequest;
import com.ticketmaster.allocation.dto.LockResponse;
import com.ticketmaster.allocation.entity.EventSeat;
import com.ticketmaster.allocation.entity.SeatStatus;
import com.ticketmaster.allocation.repository.EventSeatRepository;
import com.ticketmaster.common.error.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatLockServiceTest {

    @Mock EventSeatRepository seatRepo;
    @InjectMocks SeatLockService lockService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(lockService, "defaultTtlSeconds", 600);
    }

    private EventSeat available(UUID venueSeatId) {
        return EventSeat.builder()
                .id(UUID.randomUUID()).eventId(UUID.randomUUID())
                .venueSeatId(venueSeatId).sectionId(UUID.randomUUID())
                .priceCents(100L).currency("INR")
                .status(SeatStatus.AVAILABLE).build();
    }

    @Test
    void lock_succeeds_for_available_seats() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID s1 = UUID.randomUUID(), s2 = UUID.randomUUID();
        when(seatRepo.lockRows(eventId, List.of(s1, s2)))
                .thenReturn(List.of(available(s1), available(s2)));

        LockResponse r = lockService.lock(eventId,
                new LockRequest(userId, List.of(s1, s2), null));

        assertThat(r.seats()).hasSize(2);
        assertThat(r.lockId()).isNotNull();
        assertThat(r.totalAmountMinor()).isEqualTo(200L);
        assertThat(r.expiresAt()).isAfter(OffsetDateTime.now());
    }

    @Test
    void lock_fails_when_seat_already_locked() {
        UUID eventId = UUID.randomUUID();
        UUID s1 = UUID.randomUUID();
        EventSeat locked = available(s1);
        locked.setStatus(SeatStatus.LOCKED);
        locked.setLockExpiresAt(OffsetDateTime.now().plusMinutes(5));
        when(seatRepo.lockRows(eventId, List.of(s1))).thenReturn(List.of(locked));

        assertThatThrownBy(() -> lockService.lock(eventId,
                new LockRequest(UUID.randomUUID(), List.of(s1), null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("LOCKED");
    }

    @Test
    void lock_reclaims_expired_lock() {
        UUID eventId = UUID.randomUUID();
        UUID s1 = UUID.randomUUID();
        EventSeat expired = available(s1);
        expired.setStatus(SeatStatus.LOCKED);
        expired.setLockedBy(UUID.randomUUID());
        expired.setLockId(UUID.randomUUID());
        expired.setLockExpiresAt(OffsetDateTime.now().minusMinutes(1));
        when(seatRepo.lockRows(eventId, List.of(s1))).thenReturn(List.of(expired));

        LockResponse r = lockService.lock(eventId,
                new LockRequest(UUID.randomUUID(), List.of(s1), null));

        assertThat(r.seats()).hasSize(1);
    }

//    @Test
//    void confirm_fails_for_expired_lock() {
//        UUID lockId = UUID.randomUUID();
//        EventSeat s = available(UUID.randomUUID());
//        s.setStatus(SeatStatus.LOCKED);
//        s.setLockId(lockId);
//        s.setLockExpiresAt(OffsetDateTime.now().minusSeconds(1));
//        when(seatRepo.findByLockId(lockId)).thenReturn(List.of(s));
//
//        assertThatThrownBy(() -> lockService.confirm(
//                new ConfirmRequest(lockId, UUID.randomUUID())))
//                .isInstanceOf(BusinessException.class)
//                .hasMessageContaining("LOCK_EXPIRED");
//    }
}