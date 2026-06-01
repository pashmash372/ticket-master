package com.ticketmaster.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CheckoutRequest(
        @NotNull UUID eventId,
        @NotEmpty List<UUID> venueSeatIds
) {}