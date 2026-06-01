package com.ticketmaster.booking.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record PaymentCallbackRequest(
        @NotNull UUID paymentId,
        @NotNull UUID userId,
        @NotNull UUID eventId,
        @NotNull UUID lockId,
        long amountMinor,
        String currency,
        @NotNull String paymentStatus
) {}