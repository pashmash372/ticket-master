package com.ticketmaster.allocation.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ReleaseRequest(@NotNull UUID lockId) {}