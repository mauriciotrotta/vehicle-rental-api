package com.ironhack.vehiclerental.dto.rental;

import com.ironhack.vehiclerental.model.Rental;
import com.ironhack.vehiclerental.model.RentalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(
        Long id,
        Long customerId,
        String customerName,
        Long vehicleId,
        String vehicle,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalPrice,
        RentalStatus status) {

    public static RentalResponse from(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getCustomer().getId(),
                rental.getCustomer().getFullName(),
                rental.getVehicle().getId(),
                rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getTotalPrice(),
                rental.getStatus());
    }
}
