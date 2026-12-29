package com.ironhack.vehiclerental.dto.rental;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RentalRequest(
        @NotNull(message = "Vehicle id is required") Long vehicleId,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "End date is required") LocalDate endDate) {
}
