package com.ironhack.vehiclerental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
public class Motorbike extends Vehicle {

    @Column(nullable = false)
    private int engineCc;

    protected Motorbike() {
        // required by JPA
    }

    public Motorbike(String brand, String model, int year, String plate, BigDecimal dailyRate, int engineCc) {
        super(brand, model, year, plate, dailyRate);
        this.engineCc = engineCc;
    }

    public int getEngineCc() {
        return engineCc;
    }

    public void setEngineCc(int engineCc) {
        this.engineCc = engineCc;
    }
}
