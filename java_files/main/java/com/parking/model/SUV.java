package com.parking.model;

/**
 * SUV vehicle type - extends Vehicle
 */
public class SUV extends Vehicle {
    
    public SUV(String licensePlate) {
        super(licensePlate, VehicleType.SUV);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.SUV;
    }
}
