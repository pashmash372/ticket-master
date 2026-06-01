package com.ticketmaster.event.repository;

import com.ticketmaster.event.entity.VenueSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface VenueSeatRepository extends JpaRepository<VenueSeat, UUID> {
    List<VenueSeat> findByVenueId(UUID venueId);
    long countByVenueId(UUID venueId);
}