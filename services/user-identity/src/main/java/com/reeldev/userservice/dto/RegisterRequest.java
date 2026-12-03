package com.reeldev.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Enter your full name.")
        @Size(min = 2, max = 100, message = "Enter your full name.")
        String fullName,

        @NotBlank(message = "Enter a valid email address.")
        @Email(message = "Enter a valid email address.")
        String email,

        @NotBlank(message = "Use a password with at least 8 characters.")
        @Size(min = 8, max = 72, message = "Use a password with 8 to 72 characters.")
        String password
) {}