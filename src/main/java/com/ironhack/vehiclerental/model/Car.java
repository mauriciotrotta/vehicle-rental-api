package com.ironhack.vehiclerental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.math.BigDecimal;

@Entity
public class Car extends Vehicle {

    @Column(nullable = false)
    private int seats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Transmission transmission;

    protected Car() {
        // required by JPA
    }

    public Car(String brand, String model, int year, String plate, BigDecimal dailyRate,
               int seats, Transmission transmission) {
        super(brand, model, year, plate, dailyRate);
        this.seats = seats;
        this.transmission = transmission;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public Transmission getTransmission() {
        return transmission;
    }

    public void setTransmission(Transmission transmission) {
        this.transmission = transmission;
    }
}
