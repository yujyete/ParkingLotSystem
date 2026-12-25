package com.parking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable; // ✅ Required for Database

public class Fine implements Serializable {
    private static final long serialVersionUID = 1L; // Recommended for Serializable
    
    private String fineId;
    private String licensePlate;
    private double amount;
    private String reason;
    private boolean isPaid;
    private LocalDateTime createdDate;
    
    // ✅ NEW: Audit Trail Fields
    private LocalDateTime lastModified;
    private String modificationReason;

    public Fine(String licensePlate, double amount, String reason) {
        this.fineId = generateFineId();
        this.licensePlate = licensePlate;
        this.amount = amount;
        this.reason = reason;
        this.isPaid = false;
        // Use TimeContext if you implemented it, otherwise LocalDateTime.now()
        this.createdDate = TimeContext.now(); 
        this.lastModified = null;
        this.modificationReason = null;
    }
    
    private String generateFineId() {
        return "F-" + System.currentTimeMillis();
    }
    
    public void markAsPaid() {
        this.isPaid = true;
    }
    
    /**
     * ✅ NEW: Adjust amount with audit logging
     * Only updates if the amount is actually different
     */
    public void adjustAmount(double newAmount, String adjustmentReason) {
        if (Math.abs(this.amount - newAmount) > 0.001) { // Floating point comparison
            this.amount = newAmount;
            this.lastModified = TimeContext.now();
            this.modificationReason = adjustmentReason;
        }
    }
    
    // ✅ NEW: Allow updating the reason text (e.g. "Overstaying 25h" -> "26h")
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public String getFineDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder details = new StringBuilder();
        
        details.append(String.format("Fine %s: %s - RM %.2f (%s) - %s",
                fineId, reason, amount,
                isPaid ? "PAID" : "UNPAID",
                createdDate.format(formatter)));
        
        // ✅ NEW: Show audit trail if modified
        if (lastModified != null) {
            details.append(String.format("\n    (Updated: %s - %s)", 
                lastModified.format(formatter), modificationReason));
        }
        return details.toString();
    }
    
    // Getters
    public String getFineId() { return fineId; }
    public String getLicensePlate() { return licensePlate; }
    public double getAmount() { return amount; }
    public String getReason() { return reason; }
    public boolean isPaid() { return isPaid; }
    public LocalDateTime getCreatedDate() { return createdDate; }
}