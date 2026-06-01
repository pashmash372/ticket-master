package com.ticketmaster.allocation.repository;

import com.ticketmaster.allocation.entity.EventInventoryContext;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventInventoryContextRepository extends JpaRepository<EventInventoryContext, UUID> {}