package com.ironhack.vehiclerental.repository;

import com.ironhack.vehiclerental.model.Vehicle;
import com.ironhack.vehiclerental.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByPlateIgnoreCase(String plate);

    List<Vehicle> findByStatus(VehicleStatus status);
}
