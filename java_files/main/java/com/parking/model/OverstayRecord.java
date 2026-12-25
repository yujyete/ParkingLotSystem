package com.parking.model;

import com.parking.pattern.FineStrategy;
import java.io.Serializable;

public class OverstayRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private int lastFinedHour;         // The checkpoint (e.g., Hour 5)
    private double totalFinedAmount;   // Total accumulated fine
    private FineStrategy lastStrategy; // What strategy was used last

    public OverstayRecord(int lastFinedHour, double totalFinedAmount, FineStrategy lastStrategy) {
        this.lastFinedHour = lastFinedHour;
        this.totalFinedAmount = totalFinedAmount;
        this.lastStrategy = lastStrategy;
    }

    public int getLastFinedHour() { return lastFinedHour; }
    public void setLastFinedHour(int hour) { this.lastFinedHour = hour; }
    
    public double getTotalFinedAmount() { return totalFinedAmount; }
    public void setTotalFinedAmount(double amount) { this.totalFinedAmount = amount; }
    
    public FineStrategy getLastStrategy() { return lastStrategy; }
    public void setLastStrategy(FineStrategy strategy) { this.lastStrategy = strategy; }
}