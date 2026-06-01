package com.ticketmaster.event.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.event.dto.*;
import com.ticketmaster.event.entity.*;
import com.ticketmaster.event.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepo;
    private final VenueSectionRepository sectionRepo;
    private final VenueSeatRepository seatRepo;

    @Transactional
    public VenueResponse createVenue(VenueRequest req) {
        try {
            Venue v = venueRepo.save(Venue.builder()
                    .name(req.name()).city(req.city()).address(req.address()).build());
            return VenueResponse.from(v);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("VENUE_DUPLICATE", "Venue name already exists in this city", HttpStatus.CONFLICT);
        }
    }

    @Transactional
    public SectionResponse createSection(UUID venueId, SectionRequest req) {
        venueRepo.findById(venueId).orElseThrow(() ->
                new BusinessException("VENUE_NOT_FOUND", "Venue not found", HttpStatus.NOT_FOUND));
        try {
            VenueSection s = sectionRepo.save(VenueSection.builder()
                    .venueId(venueId)
                    .name(req.name())
                    .sortOrder(req.sortOrder() == null ? 0 : req.sortOrder())
                    .build());
            return SectionResponse.from(s);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("SECTION_DUPLICATE", "Section name already exists in this venue", HttpStatus.CONFLICT);
        }
    }

    @Transactional
    public List<String> generateSeats(UUID venueId, UUID sectionId, SeatGenerationRequest req) {
        if (!sectionRepo.existsByIdAndVenueId(sectionId, venueId)) {
            throw new BusinessException("SECTION_NOT_FOUND", "Section not found in venue", HttpStatus.NOT_FOUND);
        }
        List<VenueSeat> toSave = new ArrayList<>();
        for (String row : req.rows()) {
            for (int n = 1; n <= req.seatsPerRow(); n++) {
                toSave.add(VenueSeat.builder()
                        .venueId(venueId).sectionId(sectionId)
                        .rowLabel(row).seatNumber(n)
                        .seatCode(row + "-" + n)
                        .build());
            }
        }
        try {
            seatRepo.saveAll(toSave);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("SEAT_DUPLICATE", "Some seats already exist for this venue", HttpStatus.CONFLICT);
        }
        return toSave.stream().map(VenueSeat::getSeatCode).toList();
    }

    public List<VenueResponse> listVenues() {
        return venueRepo.findAll().stream().map(VenueResponse::from).toList();
    }
}