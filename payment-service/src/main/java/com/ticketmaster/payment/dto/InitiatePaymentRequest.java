package com.ticketmaster.payment.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record InitiatePaymentRequest(
        @NotNull UUID userId,
        @NotNull UUID eventId,
        @NotNull UUID lockId,
        @Min(1) long amountMinor,
        @NotBlank String currency
) {}