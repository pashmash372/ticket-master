package com.ticketmaster.allocation.service;

import com.ticketmaster.allocation.entity.EventInventoryContext;
import com.ticketmaster.allocation.entity.EventSeat;
import com.ticketmaster.allocation.entity.SeatStatus;
import com.ticketmaster.allocation.kafka.EventPublishedMessage;
import com.ticketmaster.allocation.repository.EventInventoryContextRepository;
import com.ticketmaster.allocation.repository.EventSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryProvisioner {

    private final EventInventoryContextRepository contextRepo;
    private final EventSeatRepository seatRepo;

    @Transactional
    public void provision(EventPublishedMessage msg) {
        // Idempotent: if context already exists, skip (Kafka redelivery safe)
        if (contextRepo.existsById(msg.eventId())) {
            log.info("Inventory already provisioned for event {}, skipping", msg.eventId());
            return;
        }
        List<EventSeat> seats = new ArrayList<>();
        for (var s : msg.seats()) {
            seats.add(EventSeat.builder()
                    .eventId(msg.eventId())
                    .venueSeatId(s.venueSeatId())
                    .sectionId(s.sectionId())
                    .priceCents(s.priceCents())
                    .currency(s.currency())
                    .status(SeatStatus.AVAILABLE)
                    .build());
        }
        seatRepo.saveAll(seats);

        contextRepo.save(EventInventoryContext.builder()
                .eventId(msg.eventId())
                .venueId(msg.venueId())
                .title(msg.title())
                .seatCount(seats.size())
                .build());

        log.info("Provisioned {} seats for event {}", seats.size(), msg.eventId());
    }
}