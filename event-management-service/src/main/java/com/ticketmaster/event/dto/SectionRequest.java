package com.ticketmaster.event.dto;

import jakarta.validation.constraints.NotBlank;

public record SectionRequest(@NotBlank String name, Integer sortOrder) {}