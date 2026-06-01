package com.ticketmaster.event.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SeatGenerationRequest(
        @NotEmpty List<String> rows,
        @Min(1) int seatsPerRow
) {}