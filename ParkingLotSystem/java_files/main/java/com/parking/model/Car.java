package com.parking.model;

/**
 * Car vehicle type - extends Vehicle
 */
public class Car extends Vehicle {
    
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.CAR;
    }
}
