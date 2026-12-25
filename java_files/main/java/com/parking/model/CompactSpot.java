package com.parking.model;

/**
 * Compact parking spot - for motorcycles only
 */
public class CompactSpot extends ParkingSpot {
    private static final double HOURLY_RATE = 2.0;
    
    public CompactSpot(String spotId) {
        super(spotId, SpotType.COMPACT, HOURLY_RATE);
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
    // Fits Motorcycles and Cars
    return vehicle.getType() == VehicleType.MOTORCYCLE || 
           vehicle.getType() == VehicleType.CAR;
}
}
