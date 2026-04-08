package com.parking.model;

/**
 * Reserved parking spot - for VIP customers
 */
public class ReservedSpot extends ParkingSpot {
    private static final double HOURLY_RATE = 10.0;
    
    public ReservedSpot(String spotId) {
        super(spotId, SpotType.RESERVED, HOURLY_RATE);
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
    // Reserved spots fit ANY vehicle type
    return true; 
    }
}
