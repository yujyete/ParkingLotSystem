package com.parking.pattern;

/**
 * Observer interface for the Observer design pattern
 * Observers are notified when parking lot state changes
 */
public interface ParkingObserver {
    /**
     * Called when the parking lot state changes
     */
    void update();
}
