package com.ticketmaster.booking.repository;

import com.ticketmaster.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByPaymentId(UUID paymentId);
    Page<Booking> findByUserId(UUID userId, Pageable pageable);
}