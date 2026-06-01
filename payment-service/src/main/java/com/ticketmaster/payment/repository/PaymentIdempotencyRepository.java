package com.ticketmaster.payment.repository;

import com.ticketmaster.payment.entity.PaymentIdempotency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentIdempotencyRepository extends JpaRepository<PaymentIdempotency, UUID> {
    Optional<PaymentIdempotency> findByUserIdAndIdempotencyKey(UUID userId, String key);
}