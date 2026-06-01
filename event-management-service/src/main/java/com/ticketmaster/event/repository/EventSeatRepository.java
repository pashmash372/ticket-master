package com.ticketmaster.event.repository;

import com.ticketmaster.event.entity.EventSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EventSeatRepository extends JpaRepository<EventSeat, UUID> {
    List<EventSeat> findByEventId(UUID eventId);
    long countByEventId(UUID eventId);
}