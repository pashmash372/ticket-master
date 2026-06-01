package com.ticketmaster.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity @Table(name = "event_seats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSeat {
    @Id @GeneratedValue @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "event_id", nullable = false, columnDefinition = "uuid")
    private UUID eventId;

    @Column(name = "venue_seat_id", nullable = false, columnDefinition = "uuid")
    private UUID venueSeatId;

    @Column(name = "section_id", nullable = false, columnDefinition = "uuid")
    private UUID sectionId;

    @Column(name = "price_cents", nullable = false) private Long priceCents;
    @Column(nullable = false) private String currency;
}