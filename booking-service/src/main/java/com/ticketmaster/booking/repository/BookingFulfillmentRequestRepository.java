package com.ticketmaster.booking.repository;

import com.ticketmaster.booking.entity.BookingFulfillmentRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BookingFulfillmentRequestRepository extends JpaRepository<BookingFulfillmentRequest, UUID> {
    Optional<BookingFulfillmentRequest> findByPaymentId(UUID paymentId);
}