package com.ticketmaster.event.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.event.dto.PricingRequest;
import com.ticketmaster.event.entity.*;
import com.ticketmaster.event.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final EventSectionPricingRepository pricingRepo;
    private final EventService eventService;
    private final VenueSectionRepository sectionRepo;

    @Transactional
    public void setPricing(UUID organiserId, UUID eventId, PricingRequest req) {
        Event e = eventService.loadOwned(eventId, organiserId);
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException("EVENT_NOT_DRAFT", "Pricing can only be set in DRAFT state", HttpStatus.CONFLICT);
        }
        for (PricingRequest.Item item : req.items()) {
            if (!sectionRepo.existsByIdAndVenueId(item.sectionId(), e.getVenueId())) {
                throw new BusinessException("SECTION_NOT_FOUND",
                        "Section " + item.sectionId() + " not in venue", HttpStatus.BAD_REQUEST);
            }
            EventSectionPricing existing = pricingRepo.findByEventIdAndSectionId(eventId, item.sectionId())
                    .orElse(EventSectionPricing.builder()
                            .eventId(eventId).sectionId(item.sectionId()).build());
            existing.setPriceCents(item.priceCents());
            existing.setCurrency(item.currency());
            try {
                pricingRepo.save(existing);
            } catch (DataIntegrityViolationException ex) {
                throw new BusinessException("PRICING_CONFLICT", "Pricing conflict", HttpStatus.CONFLICT);
            }
        }
    }
}