package com.parking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable; 
/**
 * Represents a parking ticket issued at entry
 */
public class Ticket implements Serializable {  
    private static final long serialVersionUID = 1L; 
    private String ticketId;
    private Vehicle vehicle;
    private ParkingSpot spot;
    private LocalDateTime entryTime;
    
    public Ticket(Vehicle vehicle, ParkingSpot spot, LocalDateTime entryTime) {
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
        this.ticketId = generateTicketId();
    }
    
    /**
     * Generate unique ticket ID: T-PLATE-TIMESTAMP
     */
    private String generateTicketId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return "T-" + vehicle.getLicensePlate() + "-" + timestamp;
    }
    
    /**
     * Get formatted ticket information
     */
    public String getTicketInfo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder info = new StringBuilder();
        info.append("========== PARKING TICKET ==========\n");
        info.append("Ticket ID: ").append(ticketId).append("\n");
        info.append("License Plate: ").append(vehicle.getLicensePlate()).append("\n");
        info.append("Vehicle Type: ").append(vehicle.getType()).append("\n");
        info.append("Spot: ").append(spot.getSpotId()).append("\n");
        info.append("Spot Type: ").append(spot.getType()).append("\n");
        info.append("Entry Time: ").append(entryTime.format(formatter)).append("\n");
        info.append("Hourly Rate: RM ").append(String.format("%.2f", spot.getHourlyRate())).append("\n");
        info.append("====================================\n");
        return info.toString();
    }
    
    public String getTicketId() {
        return ticketId;
    }
    
    public Vehicle getVehicle() {
        return vehicle;
    }
    
    public ParkingSpot getSpot() {
        return spot;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
}
