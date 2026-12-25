package com.parking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
/**
 * Represents a parking bill at exit
 */
public class Bill implements Serializable {  
    private static final long serialVersionUID = 1L;
    private Ticket ticket;
    private LocalDateTime exitTime;
    private long duration; // hours
    private double parkingFee;
    private List<Fine> fines;
    private double totalAmount;
    
    public Bill(Ticket ticket, LocalDateTime exitTime) {
        this.ticket = ticket;
        this.exitTime = exitTime;
        this.fines = new ArrayList<>();
        this.duration = calculateDuration();
        this.parkingFee = calculateParkingFee();
        this.totalAmount = parkingFee;
    }
    
    /**
     * Calculate duration in hours (ceiling rounding)
     */
    private long calculateDuration() {
        long minutes = ChronoUnit.MINUTES.between(ticket.getEntryTime(), exitTime);
        // Ceiling rounding: convert to hours and round up
        return (long) Math.ceil(minutes / 60.0);
    }
    
    /**
     * Calculate parking fee based on duration and spot type
     */
    private double calculateParkingFee() {
     ParkingSpot spot = ticket.getSpot();
     Vehicle vehicle = ticket.getVehicle();
        
     double rate = spot.getHourlyRate();

     // DISCOUNT RULE:
     // If vehicle is Handicapped, subtract RM 2.00 from the hourly rate.
     // (Minimum rate is 0.00, we don't pay them to park)
     if (vehicle.isHandicapped()) {
         rate = Math.max(0.0, rate - 2.0);
     }

     return duration * rate;
    }
    
    /**
     * Add fines to the bill
     */
    public void addFines(List<Fine> fines) {
        this.fines.addAll(fines);
        calculateTotalAmount();
    }
    
    /**
     * Calculate total amount including fines
     */
    private void calculateTotalAmount() {
        double fineTotal = fines.stream()
                .filter(fine -> !fine.isPaid())
                .mapToDouble(Fine::getAmount)
                .sum();
        this.totalAmount = parkingFee + fineTotal;
    }
    
    /**
     * Get detailed bill information
     */
    public String getBillDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder details = new StringBuilder();
        
        Vehicle vehicle = ticket.getVehicle();
        ParkingSpot spot = ticket.getSpot();
        
        details.append("=========== PARKING BILL ===========\n");
        details.append("License Plate: ").append(vehicle.getLicensePlate()).append("\n");
        
        //Show Vehicle Type and Flags
        details.append("Vehicle Type:  ").append(vehicle.getType()).append("\n");
        if (vehicle.isHandicapped() || vehicle.isVIP()) {
            details.append("Status:        ");
            if (vehicle.isHandicapped()) details.append("[Handicapped] ");
            if (vehicle.isVIP()) details.append("[VIP]");
            details.append("\n");
        }

        details.append("Spot:          ").append(spot.getSpotId())
               .append(" (").append(spot.getType()).append(")\n");
        details.append("Entry Time:    ").append(ticket.getEntryTime().format(formatter)).append("\n");
        details.append("Exit Time:     ").append(exitTime.format(formatter)).append("\n");
        details.append("Duration:      ").append(duration).append(" hour(s)\n");
        details.append("------------------------------------\n");
        
        //Clearer Fee Calculation Breakdown
        details.append("Parking Fee:   RM ").append(String.format("%.2f", parkingFee)).append("\n");
        details.append("Calculation:   ");
        
        if (spot.getType() == SpotType.HANDICAPPED && vehicle.isHandicapped()) {
            details.append("FREE (Handicapped Spot)");
        } 
        else if (vehicle.isHandicapped()) {
            // Show the discount math: (Base - 2) * Hours
            double baseRate = spot.getHourlyRate();
            details.append(String.format("%d hrs × (RM %.2f Base - RM 2.00 Discount)", 
                duration, baseRate));
        } 
        else {
            // Normal calculation
            details.append(String.format("%d hrs × RM %.2f", 
                duration, spot.getHourlyRate()));
        }
        details.append("\n");

        if (!fines.isEmpty()) {
            details.append("------------------------------------\n");
            details.append("Fines Breakdown:\n");
            
            // Group by Reason to avoid spamming the receipt
            java.util.Map<String, Double> fineSummary = new java.util.HashMap<>();
            
            for (Fine fine : fines) {
                if (!fine.isPaid()) {
                    fineSummary.put(fine.getReason(), 
                        fineSummary.getOrDefault(fine.getReason(), 0.0) + fine.getAmount());
                }
            }
            
            for (java.util.Map.Entry<String, Double> entry : fineSummary.entrySet()) {
                details.append(String.format("  - %s: RM %.2f\n", 
                    entry.getKey(), entry.getValue()));
            }
        }
        
        details.append("------------------------------------\n");
        details.append("TOTAL AMOUNT:  RM ").append(String.format("%.2f", totalAmount)).append("\n");
        details.append("====================================\n");
        
        return details.toString();
    }
    
    public Ticket getTicket() {
        return ticket;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public double getParkingFee() {
        return parkingFee;
    }
    
    public List<Fine> getFines() {
        return new ArrayList<>(fines);
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
}
