package com.parking.model;

import java.time.LocalDateTime;

public abstract class Vehicle implements java.io.Serializable {
    private String licensePlate;
    private VehicleType type;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private boolean isHandicapped; // ✅ The critical flag
    private boolean isVIP;

    public Vehicle(String licensePlate, VehicleType type) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.isHandicapped = false; // Default false
        this.isVIP = false;
    }
    
    // Add this Setter so UI can toggle it
    public void setHandicapped(boolean isHandicapped) {
        this.isHandicapped = isHandicapped;
    }

    public boolean isHandicapped() {
        return isHandicapped;
    }

    // ... Keep your existing getters/setters/toString ...
    public VehicleType getType() { return type; }
    public String getLicensePlate() { return licensePlate; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime t) { this.entryTime = t; }
    public boolean isVIP() { return isVIP; }
    public void setVIP(boolean vip) { isVIP = vip; }
    
    @Override
    public String toString() {
        return type + " - " + licensePlate + (isHandicapped ? " (Handicapped)" : "");
    }
}