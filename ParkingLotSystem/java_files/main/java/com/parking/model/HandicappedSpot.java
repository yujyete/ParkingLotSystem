package com.parking.model;

/**
 * Handicapped parking spot - for all vehicles
 * Free for handicapped card holders, RM 2/hour for others
 */
public class HandicappedSpot extends ParkingSpot {
    private static final double HOURLY_RATE = 2.0;
    
    public HandicappedSpot(String spotId) {
        super(spotId, SpotType.HANDICAPPED, HOURLY_RATE);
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
    // Only accessible if the flag is TRUE
    return vehicle.isHandicapped();
    }
    
    /**
     * Get effective hourly rate based on vehicle type
     * Free for handicapped card holders in handicapped spots
     */
    public double getEffectiveRate(Vehicle vehicle) {
        if (vehicle.isHandicapped()) {
            return 0.0; // Free for handicapped card holders
        }
        return HOURLY_RATE;
    }
}
