package com.ticketmaster.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity @Table(name = "venue_sections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VenueSection {
    @Id @GeneratedValue @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "venue_id", nullable = false, columnDefinition = "uuid")
    private UUID venueId;

    @Column(nullable = false) private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}