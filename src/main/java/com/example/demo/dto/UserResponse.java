package com.example.demo.dto;

import java.util.UUID;

public record UserResponse(
        UUID userId,
        String email,
        String role,
        ProfileResponse profile
) {
    public record ProfileResponse(
            String firstName,
            String secondName,
            String emergencyContact
    ) {}
}
