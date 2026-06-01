package com.ticketmaster.event.dto;

import jakarta.validation.constraints.NotBlank;

public record VenueRequest(@NotBlank String name, @NotBlank String city, String address) {}