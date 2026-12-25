package com.parking.pattern;
import java.io.Serializable;

/**
 * Strategy interface for fine calculation - Strategy Pattern
 * Different fine schemes implement this interface
 */
public interface FineStrategy {
    /**
     * Calculate fine based on overstay duration
     * @param overstayHours Number of hours over 24
     * @return Fine amount in RM
     */
    double calculateFine(long overstayHours);
    
    /**
     * Get the name of this fine scheme
     */
    String getSchemeName();
}
