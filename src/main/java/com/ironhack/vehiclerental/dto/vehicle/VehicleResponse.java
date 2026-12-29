package com.ironhack.vehiclerental.dto.vehicle;

import com.ironhack.vehiclerental.model.Car;
import com.ironhack.vehiclerental.model.Motorbike;
import com.ironhack.vehiclerental.model.Transmission;
import com.ironhack.vehiclerental.model.Van;
import com.ironhack.vehiclerental.model.Vehicle;
import com.ironhack.vehiclerental.model.VehicleStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

/** Vehicle as returned by the API. Fields of other types are left out of the JSON. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VehicleResponse(
        Long id,
        VehicleType type,
        String brand,
        String model,
        int year,
        String plate,
        BigDecimal dailyRate,
        VehicleStatus status,
        Integer seats,
        Transmission transmission,
        Integer engineCc,
        Integer cargoCapacityKg) {

    public static VehicleResponse from(Vehicle vehicle) {
        if (vehicle instanceof Car car) {
            return new VehicleResponse(car.getId(), VehicleType.CAR, car.getBrand(), car.getModel(), car.getYear(),
                    car.getPlate(), car.getDailyRate(), car.getStatus(),
                    car.getSeats(), car.getTransmission(), null, null);
        }
        if (vehicle instanceof Motorbike bike) {
            return new VehicleResponse(bike.getId(), VehicleType.MOTORBIKE, bike.getBrand(), bike.getModel(),
                    bike.getYear(), bike.getPlate(), bike.getDailyRate(), bike.getStatus(),
                    null, null, bike.getEngineCc(), null);
        }
        Van van = (Van) vehicle;
        return new VehicleResponse(van.getId(), VehicleType.VAN, van.getBrand(), van.getModel(), van.getYear(),
                van.getPlate(), van.getDailyRate(), van.getStatus(),
                null, null, null, van.getCargoCapacityKg());
    }
}
