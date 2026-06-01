package com.ticketmaster.allocation.repository;

import com.ticketmaster.allocation.entity.AllocationIdempotency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface AllocationIdempotencyRepository extends JpaRepository<AllocationIdempotency, UUID> {
    Optional<AllocationIdempotency> findByIdempotencyKeyAndOperation(String key, String operation);
}