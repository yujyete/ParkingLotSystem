package com.parking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.io.Serializable; 

/**
 * Represents a row of parking spots on a floor
 */
public class ParkingRow implements Serializable {  
    private static final long serialVersionUID = 1L; 
    private int rowNumber;
    private List<ParkingSpot> spots;
    
    public ParkingRow(int rowNumber) {
        this.rowNumber = rowNumber;
        this.spots = new ArrayList<>();
    }
    
    public void addSpot(ParkingSpot spot) {
        spots.add(spot);
    }
    
    public List<ParkingSpot> getAvailableSpots() {
        return spots.stream()
                .filter(ParkingSpot::isAvailable)
                .collect(Collectors.toList());
    }
    
    public List<ParkingSpot> getSpots() {
        return new ArrayList<>(spots);
    }
    
    public int getRowNumber() {
        return rowNumber;
    }
    
    public int getTotalSpots() {
        return spots.size();
    }
    
    public int getOccupiedSpots() {
        return (int) spots.stream()
                .filter(spot -> !spot.isAvailable())
                .count();
    }
}
