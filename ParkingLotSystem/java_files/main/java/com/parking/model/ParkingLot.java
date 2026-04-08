package com.parking.model;

import com.parking.pattern.ParkingObserver;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
/**
 * Main ParkingLot class - Subject in Observer pattern
 * Manages multiple floors and notifies observers of state changes
 */
public class ParkingLot implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private List<Floor> floors;
    private transient List<ParkingObserver> observers; // Change this line!
    
    public ParkingLot(String name) {
        this.name = name;
        this.floors = new ArrayList<>();
        this.observers = new ArrayList<>();
    }
    
    /**
     * Add a floor to the parking lot
     */
    public void addFloor(Floor floor) {
        floors.add(floor);
        notifyObservers();
    }
    
    /**
     * Find available spots that can fit a specific vehicle type
     * Updated to accept isHandicapped flag
     */
    public List<ParkingSpot> findAvailableSpots(VehicleType vehicleType, boolean isHandicapped) {
        List<ParkingSpot> availableSpots = new ArrayList<>();
        
        // Create a temporary vehicle to test compatibility
        Vehicle tempVehicle = createTempVehicle(vehicleType, isHandicapped);
        
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getAllAvailableSpots()) {
                if (spot.canFitVehicle(tempVehicle)) {
                    availableSpots.add(spot);
                }
            }
        }
        
        return availableSpots;
    }
    
    // Overload for backward compatibility (defaults to false)
    public List<ParkingSpot> findAvailableSpots(VehicleType vehicleType) {
        return findAvailableSpots(vehicleType, false);
    }
    
    /**
     * Helper method to create temporary vehicle for testing
     * Updated: Removes HANDICAPPED Enum usage, uses flag instead
     */
    private Vehicle createTempVehicle(VehicleType type, boolean isHandicapped) {
        Vehicle v;
        switch (type) {
            case MOTORCYCLE:
                v = new Motorcycle("TEMP");
                break;
            case SUV:
                v = new SUV("TEMP");
                break;
            case CAR:
            default:
                v = new Car("TEMP");
                break;
        }
        // We set the flag here so the Spot logic can check it
        v.setHandicapped(isHandicapped);
        return v;
    }
    
    /**
     * Find a specific spot by ID across all floors
     */
    public ParkingSpot findSpotById(String spotId) {
        for (Floor floor : floors) {
            ParkingSpot spot = floor.findSpotById(spotId);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }
    
    /**
     * Get occupancy rate as a percentage
     */
    public double getOccupancyRate() {
        int total = getTotalSpots();
        if (total == 0) return 0.0;
        return ((double) getOccupiedSpots() / total) * 100.0;
    }
    
    /**
     * Get total number of spots
     */
    public int getTotalSpots() {
        return floors.stream()
                .mapToInt(Floor::getTotalSpots)
                .sum();
    }
    
    /**
     * Get number of occupied spots
     */
    public int getOccupiedSpots() {
        return floors.stream()
                .mapToInt(Floor::getOccupiedSpots)
                .sum();
    }
    
    /**
     * Get all currently parked vehicles
     */
    public List<Vehicle> getCurrentVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        for (Floor floor : floors) {
            for (ParkingRow row : floor.getRows()) {
                for (ParkingSpot spot : row.getSpots()) {
                    if (!spot.isAvailable() && spot.getCurrentVehicle() != null) {
                        vehicles.add(spot.getCurrentVehicle());
                    }
                }
            }
        }
        return vehicles;
    }
    
    // Observer Pattern Methods
    
    public void attach(ParkingObserver observer) {
        if (observers == null) observers = new ArrayList<>(); // Add this safety check
        observers.add(observer);
    }
    
    public void detach(ParkingObserver observer) {
        observers.remove(observer);
    }
    
    public void notifyObservers() {
        for (ParkingObserver observer : observers) {
            observer.update();
        }
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public List<Floor> getFloors() {
        return new ArrayList<>(floors);
    }
}