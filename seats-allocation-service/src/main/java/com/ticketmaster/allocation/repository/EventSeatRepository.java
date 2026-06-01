package com.ticketmaster.allocation.repository;

import com.ticketmaster.allocation.entity.EventSeat;
import com.ticketmaster.allocation.entity.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

//public interface EventSeatRepository extends JpaRepository<EventSeat, UUID> {
//
//    List<EventSeat> findByEventId(UUID eventId);
//    List<EventSeat> findByEventIdAndStatus(UUID eventId, SeatStatus status);
//    List<EventSeat> findByLockId(UUID lockId);
//
//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("SELECT s FROM EventSeat s WHERE s.eventId = :eventId AND s.venueSeatId IN :venueSeatIds")
//    List<EventSeat> lockRows(@Param("eventId") UUID eventId,
//                             @Param("venueSeatIds") List<UUID> venueSeatIds);
//
//    List<EventSeat> findByBookingId(UUID bookingId);
//}

public interface EventSeatRepository extends JpaRepository<EventSeat, UUID> {

    List<EventSeat> findByEventId(UUID eventId);
    List<EventSeat> findByEventIdAndStatus(UUID eventId, SeatStatus status);
    List<EventSeat> findByLockId(UUID lockId);
    List<EventSeat> findByBookingId(UUID bookingId);    // ← THIS LINE IS NEW

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM EventSeat s WHERE s.eventId = :eventId AND s.venueSeatId IN :venueSeatIds")
    List<EventSeat> lockRows(@Param("eventId") UUID eventId,
                             @Param("venueSeatIds") List<UUID> venueSeatIds);
}