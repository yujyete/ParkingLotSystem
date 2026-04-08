package com.parking.pattern;

public class FixedFineStrategy implements FineStrategy {
    private static final long serialVersionUID = 1L;
    private static final double FIXED_FINE = 50.0;
    
    @Override
    public double calculateFine(long overstayHours) {
        if (overstayHours > 0) {
            return FIXED_FINE;
        }
        return 0.0;
    }
    
    @Override
    public String getSchemeName() {
        return "Fixed Fine Scheme (RM 50 flat)";
    }
}