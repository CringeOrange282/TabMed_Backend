package com.example.demo.dto;

import com.example.demo.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Enter email")
        @Email(message = "incorrect email")
        String email,

        @NotBlank(message = "Enter password")
        @Size(min = 6, max = 32, message = "Password must be between 6 and 32 characters")
        String password,

        @NotNull(message = "Role is required")
        Role role) {}
