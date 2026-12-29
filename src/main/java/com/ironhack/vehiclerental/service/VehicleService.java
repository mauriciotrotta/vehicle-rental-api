package com.ironhack.vehiclerental.service;

import com.ironhack.vehiclerental.dto.vehicle.VehicleRequest;
import com.ironhack.vehiclerental.dto.vehicle.VehicleResponse;
import com.ironhack.vehiclerental.dto.vehicle.VehicleType;
import com.ironhack.vehiclerental.exception.BadRequestException;
import com.ironhack.vehiclerental.exception.ConflictException;
import com.ironhack.vehiclerental.exception.ResourceNotFoundException;
import com.ironhack.vehiclerental.model.Car;
import com.ironhack.vehiclerental.model.Motorbike;
import com.ironhack.vehiclerental.model.Van;
import com.ironhack.vehiclerental.model.Vehicle;
import com.ironhack.vehiclerental.model.VehicleStatus;
import com.ironhack.vehiclerental.repository.RentalRepository;
import com.ironhack.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final RentalRepository rentalRepository;

    public VehicleService(VehicleRepository vehicleRepository, RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll(VehicleStatus status) {
        List<Vehicle> vehicles = status == null ? vehicleRepository.findAll() : vehicleRepository.findByStatus(status);
        return vehicles.stream().map(VehicleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return VehicleResponse.from(getVehicle(id));
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (vehicleRepository.existsByPlateIgnoreCase(request.plate())) {
            throw new ConflictException("A vehicle with plate " + request.plate() + " already exists");
        }
        Vehicle vehicle = switch (request.type()) {
            case CAR -> new Car(request.brand(), request.model(), request.year(), request.plate(),
                    request.dailyRate(), required(request.seats(), "seats", VehicleType.CAR),
                    required(request.transmission(), "transmission", VehicleType.CAR));
            case MOTORBIKE -> new Motorbike(request.brand(), request.model(), request.year(), request.plate(),
                    request.dailyRate(), required(request.engineCc(), "engineCc", VehicleType.MOTORBIKE));
            case VAN -> new Van(request.brand(), request.model(), request.year(), request.plate(),
                    request.dailyRate(), required(request.cargoCapacityKg(), "cargoCapacityKg", VehicleType.VAN));
        };
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        }
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = getVehicle(id);
        if (typeOf(vehicle) != request.type()) {
            throw new BadRequestException("The type of an existing vehicle cannot be changed");
        }
        if (!vehicle.getPlate().equalsIgnoreCase(request.plate())
                && vehicleRepository.existsByPlateIgnoreCase(request.plate())) {
            throw new ConflictException("A vehicle with plate " + request.plate() + " already exists");
        }

        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setPlate(request.plate());
        vehicle.setDailyRate(request.dailyRate());
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        }

        if (vehicle instanceof Car car) {
            car.setSeats(required(request.seats(), "seats", VehicleType.CAR));
            car.setTransmission(required(request.transmission(), "transmission", VehicleType.CAR));
        } else if (vehicle instanceof Motorbike bike) {
            bike.setEngineCc(required(request.engineCc(), "engineCc", VehicleType.MOTORBIKE));
        } else if (vehicle instanceof Van van) {
            van.setCargoCapacityKg(required(request.cargoCapacityKg(), "cargoCapacityKg", VehicleType.VAN));
        }
        return VehicleResponse.from(vehicle);
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getVehicle(id);
        if (rentalRepository.existsByVehicleId(id)) {
            throw new ConflictException("Vehicle " + id + " has rentals and cannot be deleted. Set it to MAINTENANCE instead");
        }
        vehicleRepository.delete(vehicle);
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }

    private VehicleType typeOf(Vehicle vehicle) {
        if (vehicle instanceof Car) {
            return VehicleType.CAR;
        }
        if (vehicle instanceof Motorbike) {
            return VehicleType.MOTORBIKE;
        }
        return VehicleType.VAN;
    }

    /** A field that only exists for one vehicle type must be present when that type is used. */
    private <T> T required(T value, String field, VehicleType type) {
        if (value == null) {
            throw new BadRequestException("Field '" + field + "' is required for type " + type);
        }
        return value;
    }
}
