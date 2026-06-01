package com.ticketmaster.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name = "booking_fulfillment_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookingFulfillmentRequest {

    @Id @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "payment_id", nullable = false, unique = true, columnDefinition = "uuid")
    private UUID paymentId;

    @Column(name = "user_id", nullable = false, columnDefinition = "uuid")
    private UUID userId;

    @Column(name = "event_id", nullable = false, columnDefinition = "uuid")
    private UUID eventId;

    @Column(name = "lock_id", nullable = false, columnDefinition = "uuid")
    private UUID lockId;

    @Column(name = "booking_id", columnDefinition = "uuid")
    private UUID bookingId;

    @Column(nullable = false)
    private String status; // RECEIVED / PROCESSING / COMPLETED / FAILED

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "received_at", nullable = false, updatable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @PrePersist void onCreate() {
        receivedAt = OffsetDateTime.now();
        if (status == null) status = "RECEIVED";
    }
}