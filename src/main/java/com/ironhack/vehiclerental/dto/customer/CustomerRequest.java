package com.ironhack.vehiclerental.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @Pattern(regexp = "^$|^[0-9+ ()-]{6,20}$", message = "Phone number is not valid") String phone,
        @NotBlank(message = "Driver license is required") String driverLicense) {
}
