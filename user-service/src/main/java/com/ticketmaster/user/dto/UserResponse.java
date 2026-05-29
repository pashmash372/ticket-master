package com.ticketmaster.user.dto;

import com.ticketmaster.user.entity.User;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id, String email, String fullName, String phone,
        String role, String status, OffsetDateTime createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.getPhone(),
                u.getRole().name(), u.getStatus().name(), u.getCreatedAt());
    }
}