package com.ticketmaster.user.dto;

import java.util.UUID;

public record TokenResponse(
        UUID userId, String email, String role,
        String accessToken, String refreshToken, long expiresInSeconds
) {}