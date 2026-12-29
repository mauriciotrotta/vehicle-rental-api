package com.ironhack.vehiclerental.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email is required") @Email(message = "Email must have a valid format") String email,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must have between 8 and 72 characters") String password,
        @NotBlank(message = "Full name is required") String fullName,
        String phone,
        @NotBlank(message = "Driver license is required") String driverLicense) {
}
