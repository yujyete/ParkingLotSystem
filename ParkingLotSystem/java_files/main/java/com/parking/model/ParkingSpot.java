package com.parking.model;

import java.io.Serializable;

/**
 * Abstract base class for parking spots
 * Demonstrates inheritance, encapsulation, and polymorphism
 */
public abstract class ParkingSpot implements Serializable {  
    private static final long serialVersionUID = 1L;  
    private String spotId;
    private SpotType type;
    private SpotStatus status;
    private Vehicle currentVehicle;
    private double hourlyRate;
    
    public ParkingSpot(String spotId, SpotType type, double hourlyRate) {
        this.spotId = spotId;
        this.type = type;
        this.hourlyRate = hourlyRate;
        this.status = SpotStatus.AVAILABLE;
        this.currentVehicle = null;
    }
    
    /**
     * Abstract method to assign vehicle - polymorphism
     * Each spot type implements its own rules
     */
    public abstract boolean assignVehicle(Vehicle vehicle);
    
    /**
     * Abstract method to check if vehicle can fit
     */
    public abstract boolean canFitVehicle(Vehicle vehicle);
    
    /**
     * Remove vehicle from spot
     */
    public Vehicle removeVehicle() {
        Vehicle vehicle = this.currentVehicle;
        this.currentVehicle = null;
        this.status = SpotStatus.AVAILABLE;
        return vehicle;
    }
    
    /**
     * Check if spot is available
     */
    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }
    
    // Getters - Encapsulation
    public String getSpotId() {
        return spotId;
    }
    
    public SpotType getType() {
        return type;
    }
    
    public SpotStatus getStatus() {
        return status;
    }
    
    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }
    
    public double getHourlyRate() {
        return hourlyRate;
    }
    
    // Protected setter for use by subclasses
    protected void setCurrentVehicle(Vehicle vehicle) {
        this.currentVehicle = vehicle;
    }
    
    protected void setStatus(SpotStatus status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return spotId + " (" + type + ") - " + status;
    }
}
