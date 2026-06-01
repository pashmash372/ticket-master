package com.ticketmaster.booking.service;

import com.ticketmaster.booking.client.AllocationClient;
import com.ticketmaster.booking.dto.PaymentCallbackRequest;
import com.ticketmaster.booking.entity.*;
import com.ticketmaster.booking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingFinalizer {

    private final BookingRepository bookingRepo;
    private final BookingItemRepository itemRepo;
    private final TicketRepository ticketRepo;
    private final BookingFulfillmentRequestRepository fulfillmentRepo;
    private final AllocationClient allocationClient;
    private final TicketCodeGenerator codeGen;

    /**
     * Handles payment-service callback. Idempotent on (payment_id) via fulfillment record.
     * On payment SUCCESS: confirm seats, create booking, items, tickets.
     * On payment FAILED: release seats, mark FAILED.
     */
    @Transactional
    public void handlePaymentCallback(PaymentCallbackRequest req) {
        // Step 1: dedupe via fulfillment_requests
        Optional<BookingFulfillmentRequest> existing = fulfillmentRepo.findByPaymentId(req.paymentId());
        if (existing.isPresent() && "COMPLETED".equals(existing.get().getStatus())) {
            log.info("Fulfillment for payment {} already COMPLETED, skipping", req.paymentId());
            return;
        }

        BookingFulfillmentRequest fr = existing.orElseGet(() ->
                fulfillmentRepo.save(BookingFulfillmentRequest.builder()
                        .paymentId(req.paymentId())
                        .userId(req.userId())
                        .eventId(req.eventId())
                        .lockId(req.lockId())
                        .status("RECEIVED")
                        .build()));
        fr.setStatus("PROCESSING");
        fulfillmentRepo.save(fr);

        try {
            if ("FAILED".equals(req.paymentStatus()) || "CANCELLED".equals(req.paymentStatus())) {
                allocationClient.releaseSeats(req.lockId(),
                        "release:" + req.paymentId());
                fr.setStatus("COMPLETED");
                fr.setCompletedAt(OffsetDateTime.now());
                fulfillmentRepo.save(fr);
                log.info("Payment {} failed/cancelled — seats released", req.paymentId());
                return;
            }

            if (!"SUCCESS".equals(req.paymentStatus())) {
                log.warn("Ignoring non-terminal payment status {}", req.paymentStatus());
                return;
            }

            // SUCCESS PATH
            // Idempotency: if a booking already exists for this paymentId, skip
            Optional<Booking> existingBooking = bookingRepo.findByPaymentId(req.paymentId());
            if (existingBooking.isPresent()) {
                fr.setStatus("COMPLETED");
                fr.setBookingId(existingBooking.get().getId());
                fr.setCompletedAt(OffsetDateTime.now());
                fulfillmentRepo.save(fr);
                return;
            }

            // Create booking shell first to get a bookingId for seat confirmation
            Booking booking = bookingRepo.save(Booking.builder()
                    .paymentId(req.paymentId())
                    .userId(req.userId())
                    .eventId(req.eventId())
                    .lockId(req.lockId())
                    .status(BookingStatus.PENDING)
                    .totalAmountMinor(req.amountMinor())
                    .currency(req.currency())
                    .build());

            // Confirm seats in allocation-service (this also returns the locked seats)
            allocationClient.confirmSeats(req.lockId(), booking.getId(),
                    "confirm:" + req.paymentId());

            // Re-fetch locked seats info from allocation-service is needed for items.
            // Trick: we already know the seats from the lock — but we lost them across the webhook.
            // Solution: ask allocation-service via the lock-id endpoint? We don't have a GET /locks/{id}.
            // Instead we look up the seats via the booking-service's own snapshot below.
            // Since allocationClient.confirmSeats marks them BOOKED, we can re-query event_seats by bookingId.
            List<AllocationClient.LockedSeatRef> seats = fetchBookedSeats(booking.getId(), req);

            // Create booking items + tickets
            List<BookingItem> items = new ArrayList<>();
            for (AllocationClient.LockedSeatRef s : seats) {
                items.add(itemRepo.save(BookingItem.builder()
                        .bookingId(booking.getId())
                        .eventSeatId(s.eventSeatId())
                        .sectionId(s.sectionId())
                        .priceMinor(s.priceCents())
                        .build()));
            }
            for (BookingItem it : items) {
                ticketRepo.save(Ticket.builder()
                        .bookingId(booking.getId())
                        .bookingItemId(it.getId())
                        .ticketNumber(codeGen.generateTicketNumber())
                        .ticketCode(codeGen.generateTicketCode())
                        .status(TicketStatus.ISSUED)
                        .build());
            }

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepo.save(booking);

            fr.setStatus("COMPLETED");
            fr.setBookingId(booking.getId());
            fr.setCompletedAt(OffsetDateTime.now());
            fulfillmentRepo.save(fr);
            log.info("Booking {} CONFIRMED with {} tickets for payment {}",
                    booking.getId(), items.size(), req.paymentId());

        } catch (Exception e) {
            fr.setStatus("FAILED");
            fr.setLastError(e.getMessage());
            fulfillmentRepo.save(fr);
            log.error("Booking finalization failed for payment {}", req.paymentId(), e);
            throw e;
        }
    }

    /**
     * Pulls booked seats for this booking via allocation-service.
     * We add a tiny endpoint there next: GET /internal/seats/by-booking/{bookingId}.
     * Defined inline here as an HTTP call to keep coupling explicit.
     */
    private List<AllocationClient.LockedSeatRef> fetchBookedSeats(UUID bookingId,
                                                                  PaymentCallbackRequest req) {
        return allocationClient.fetchSeatsByBooking(bookingId);
    }
}