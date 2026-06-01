package com.ticketmaster.payment.dto;

import java.util.UUID;

public record InitiatePaymentResponse(
        UUID paymentId,
        String provider,
        String providerOrderId,
        long amountMinor,
        String currency,
        String status
) {}