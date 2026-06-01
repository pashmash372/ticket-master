package com.ticketmaster.event.repository;

import com.ticketmaster.event.entity.VenueSection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface VenueSectionRepository extends JpaRepository<VenueSection, UUID> {
    List<VenueSection> findByVenueIdOrderBySortOrder(UUID venueId);
    boolean existsByIdAndVenueId(UUID id, UUID venueId);
}