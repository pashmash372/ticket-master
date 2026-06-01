package com.ticketmaster.payment.dto;

import java.util.UUID;

public record BookingCallbackRequest(
        UUID paymentId,
        UUID userId,
        UUID eventId,
        UUID lockId,
        long amountMinor,
        String currency,
        String paymentStatus
) {}