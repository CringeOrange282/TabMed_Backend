package com.example.demo.dto;

import java.util.UUID;

public record UserResponse(UUID id,
                           String firstName,
                           String secondName,
                           String email,
                           String role,
                           String emergencyContact
) {
}
