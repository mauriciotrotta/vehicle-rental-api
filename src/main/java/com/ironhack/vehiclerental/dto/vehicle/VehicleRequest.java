package com.ironhack.vehiclerental.dto.vehicle;

import com.ironhack.vehiclerental.model.Transmission;
import com.ironhack.vehiclerental.model.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Body for creating or updating a vehicle. The common fields are always required. The fields
 * that belong to one type (seats, engineCc, cargoCapacityKg) are checked by the service,
 * because bean validation cannot require a field depending on another field's value.
 */
public record VehicleRequest(
        @NotNull(message = "Type is required (CAR, MOTORBIKE or VAN)") VehicleType type,
        @NotBlank(message = "Brand is required") String brand,
        @NotBlank(message = "Model is required") String model,
        @Min(value = 1980, message = "Year must be 1980 or later")
        @Max(value = 2100, message = "Year is not valid") int year,
        @NotBlank(message = "Plate is required") String plate,
        @NotNull(message = "Daily rate is required")
        @DecimalMin(value = "0.01", message = "Daily rate must be greater than zero") BigDecimal dailyRate,
        VehicleStatus status,
        @Positive(message = "Seats must be positive") Integer seats,
        Transmission transmission,
        @Positive(message = "Engine size must be positive") Integer engineCc,
        @Positive(message = "Cargo capacity must be positive") Integer cargoCapacityKg) {
}
