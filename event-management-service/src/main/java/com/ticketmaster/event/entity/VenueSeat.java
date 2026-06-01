package com.ticketmaster.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity @Table(name = "venue_seats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VenueSeat {
    @Id @GeneratedValue @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "venue_id", nullable = false, columnDefinition = "uuid")
    private UUID venueId;

    @Column(name = "section_id", nullable = false, columnDefinition = "uuid")
    private UUID sectionId;

    @Column(name = "seat_code", nullable = false) private String seatCode;
    @Column(name = "row_label", nullable = false) private String rowLabel;
    @Column(name = "seat_number", nullable = false) private Integer seatNumber;
}