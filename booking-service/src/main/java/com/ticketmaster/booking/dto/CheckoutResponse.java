package com.ticketmaster.booking.dto;

import java.util.UUID;

public record CheckoutResponse(
        UUID lockId,
        UUID paymentId,
        String providerOrderId,
        long amountMinor,
        String currency,
        String status,
        String message
) {}