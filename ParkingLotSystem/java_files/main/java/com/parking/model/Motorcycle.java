package com.parking.model;

/**
 * Motorcycle vehicle type - extends Vehicle
 */
public class Motorcycle extends Vehicle {
    
    public Motorcycle(String licensePlate) {
        super(licensePlate, VehicleType.MOTORCYCLE);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }
}
