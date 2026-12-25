package com.parking.pattern;

public class ProgressiveFineStrategy implements FineStrategy {
    private static final long serialVersionUID = 1L;
    
    @Override
    public double calculateFine(long overstayHours) {
        if (overstayHours <= 0) {
            return 0.0;
        }
        
        double fine = 0.0;
        
        if (overstayHours <= 24) {
            fine = 50.0;
        } else if (overstayHours <= 48) {
            fine = 50.0 + 100.0;
        } else if (overstayHours <= 72) {
            fine = 50.0 + 100.0 + 150.0;
        } else {
            fine = 50.0 + 100.0 + 150.0 + 200.0;
        }
        
        return fine;
    }
    
    @Override
    public String getSchemeName() {
        return "Progressive Fine Scheme (0-24h: RM 50, 24-48h: +RM 100, 48-72h: +RM 150, 72h+: +RM 200)";
    }
}