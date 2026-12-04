package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Enter your email")
        @Email(message = "Incorrect email")
        String email,
        @NotBlank(message = "Enter password")
        String password) {
}
