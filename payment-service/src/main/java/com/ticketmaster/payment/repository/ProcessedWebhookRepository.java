package com.ticketmaster.payment.repository;

import com.ticketmaster.payment.entity.ProcessedWebhook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessedWebhookRepository extends JpaRepository<ProcessedWebhook, UUID> {
    boolean existsByProviderAndProviderEventId(String provider, String providerEventId);
}