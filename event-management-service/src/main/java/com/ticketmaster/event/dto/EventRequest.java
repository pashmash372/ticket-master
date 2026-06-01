package com.ticketmaster.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EventRequest(
        @NotNull UUID venueId,
        @NotBlank String title,
        String category,
        @NotNull OffsetDateTime startsAt,
        @NotNull OffsetDateTime endsAt
) {}