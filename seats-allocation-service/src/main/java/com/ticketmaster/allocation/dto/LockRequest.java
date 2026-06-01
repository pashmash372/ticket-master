package com.ticketmaster.allocation.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record LockRequest(
        @NotNull UUID userId,
        @NotEmpty List<UUID> venueSeatIds,
        Integer ttlSecondsOverride
) {}