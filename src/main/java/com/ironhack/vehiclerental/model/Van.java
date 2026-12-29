package com.ironhack.vehiclerental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
public class Van extends Vehicle {

    @Column(nullable = false)
    private int cargoCapacityKg;

    protected Van() {
        // required by JPA
    }

    public Van(String brand, String model, int year, String plate, BigDecimal dailyRate, int cargoCapacityKg) {
        super(brand, model, year, plate, dailyRate);
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public int getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    public void setCargoCapacityKg(int cargoCapacityKg) {
        this.cargoCapacityKg = cargoCapacityKg;
    }
}
