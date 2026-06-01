package com.ticketmaster.event.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record PricingRequest(@NotEmpty @Valid List<Item> items) {
    public record Item(
            @NotNull UUID sectionId,
            @Min(0) long priceCents,
            @NotBlank String currency
    ) {}
}