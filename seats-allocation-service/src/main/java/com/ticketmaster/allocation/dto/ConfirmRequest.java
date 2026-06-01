package com.ticketmaster.allocation.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ConfirmRequest(@NotNull UUID lockId, @NotNull UUID bookingId) {}