package com.parking.model;

/**
 * Regular parking spot - for motorcycles, cars, and SUVs
 */
public class RegularSpot extends ParkingSpot {
    private static final double HOURLY_RATE = 5.0;
    
    public RegularSpot(String spotId) {
        super(spotId, SpotType.REGULAR, HOURLY_RATE);
    }
    
    @Override
    public boolean assignVehicle(Vehicle vehicle) {
        if (canFitVehicle(vehicle) && isAvailable()) {
            setCurrentVehicle(vehicle);
            setStatus(SpotStatus.OCCUPIED);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean canFitVehicle(Vehicle vehicle) {
    // Fits Cars and SUVs (No Motorcycles)
    return vehicle.getType() == VehicleType.CAR || 
           vehicle.getType() == VehicleType.SUV;
    }
}
