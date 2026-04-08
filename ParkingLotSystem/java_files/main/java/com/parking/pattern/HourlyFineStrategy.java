package com.parking.pattern;

public class HourlyFineStrategy implements FineStrategy {
    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 20.0;
    
    @Override
    public double calculateFine(long overstayHours) {
        if (overstayHours > 0) {
            return overstayHours * HOURLY_RATE;
        }
        return 0.0;
    }
    
    @Override
    public String getSchemeName() {
        return "Hourly Fine Scheme (RM 20 per hour)";
    }
}