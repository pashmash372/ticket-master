package com.ticketmaster.booking.service;

import com.ticketmaster.booking.client.AllocationClient;
import com.ticketmaster.booking.dto.PaymentCallbackRequest;
import com.ticketmaster.booking.entity.Booking;
import com.ticketmaster.booking.entity.BookingFulfillmentRequest;
import com.ticketmaster.booking.entity.BookingStatus;
import com.ticketmaster.booking.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingFinalizerTest {

    @Mock BookingRepository bookingRepo;
    @Mock BookingItemRepository itemRepo;
    @Mock TicketRepository ticketRepo;
    @Mock BookingFulfillmentRequestRepository fulfillmentRepo;
    @Mock AllocationClient allocationClient;
    @Mock TicketCodeGenerator codeGen;
    @InjectMocks BookingFinalizer finalizer;

    private PaymentCallbackRequest callback(String status) {
        return new PaymentCallbackRequest(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), 500000L, "INR", status);
    }

    @Test
    void already_completed_callback_is_skipped() {
        PaymentCallbackRequest req = callback("SUCCESS");
        BookingFulfillmentRequest done = BookingFulfillmentRequest.builder()
                .paymentId(req.paymentId()).status("COMPLETED").build();
        when(fulfillmentRepo.findByPaymentId(req.paymentId())).thenReturn(Optional.of(done));

        finalizer.handlePaymentCallback(req);

        verify(bookingRepo, never()).save(any());
        verify(allocationClient, never()).confirmSeats(any(), any(), any());
    }

    @Test
    void failed_payment_releases_seats() {
        PaymentCallbackRequest req = callback("FAILED");
        when(fulfillmentRepo.findByPaymentId(req.paymentId())).thenReturn(Optional.empty());
        when(fulfillmentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        finalizer.handlePaymentCallback(req);

        verify(allocationClient).releaseSeats(eq(req.lockId()), any());
        verify(bookingRepo, never()).save(any());
    }

    @Test
    void duplicate_booking_for_same_payment_is_skipped() {
        PaymentCallbackRequest req = callback("SUCCESS");
        Booking existing = Booking.builder()
                .id(UUID.randomUUID()).paymentId(req.paymentId())
                .userId(req.userId()).eventId(req.eventId()).lockId(req.lockId())
                .status(BookingStatus.CONFIRMED)
                .totalAmountMinor(req.amountMinor()).currency(req.currency())
                .build();
        when(fulfillmentRepo.findByPaymentId(req.paymentId())).thenReturn(Optional.empty());
        when(fulfillmentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepo.findByPaymentId(req.paymentId())).thenReturn(Optional.of(existing));

        finalizer.handlePaymentCallback(req);

        verify(allocationClient, never()).confirmSeats(any(), any(), any());
    }
}