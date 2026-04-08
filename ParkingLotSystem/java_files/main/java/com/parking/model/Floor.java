package com.parking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.io.Serializable;

/**
 * Represents a floor in the parking lot
 */
public class Floor implements Serializable {  
    private static final long serialVersionUID = 1L; 
    private int floorNumber;
    private List<ParkingRow> rows;
    
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.rows = new ArrayList<>();
    }
    
    public void addRow(ParkingRow row) {
        rows.add(row);
    }
    
    /**
     * Get available spots of a specific type
     */
    public List<ParkingSpot> getAvailableSpots(SpotType type) {
        return rows.stream()
                .flatMap(row -> row.getSpots().stream())
                .filter(spot -> spot.isAvailable() && spot.getType() == type)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all available spots on this floor
     */
    public List<ParkingSpot> getAllAvailableSpots() {
        return rows.stream()
                .flatMap(row -> row.getAvailableSpots().stream())
                .collect(Collectors.toList());
    }
    
    /**
     * Find a spot by its ID
     */
    public ParkingSpot findSpotById(String spotId) {
        return rows.stream()
                .flatMap(row -> row.getSpots().stream())
                .filter(spot -> spot.getSpotId().equals(spotId))
                .findFirst()
                .orElse(null);
    }
    
    public int getFloorNumber() {
        return floorNumber;
    }
    
    public List<ParkingRow> getRows() {
        return new ArrayList<>(rows);
    }
    
    public int getTotalSpots() {
        return rows.stream()
                .mapToInt(ParkingRow::getTotalSpots)
                .sum();
    }
    
    public int getOccupiedSpots() {
        return rows.stream()
                .mapToInt(ParkingRow::getOccupiedSpots)
                .sum();
    }
    
    public int getAvailableSpotCount() {
        return getTotalSpots() - getOccupiedSpots();
    }
}
