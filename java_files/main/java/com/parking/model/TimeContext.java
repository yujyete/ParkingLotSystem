package com.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class TimeContext {
    private static Duration timeOffset = Duration.ZERO;
    
    // The new "System Clock"
    public static LocalDateTime now() {
        return LocalDateTime.now().plus(timeOffset);
    }
    
    // The "Time Machine" controls
    public static void fastForward(long hours, long minutes) {
        timeOffset = timeOffset.plusHours(hours).plusMinutes(minutes);
    }
    
    public static String getOffsetDescription() {
        if (timeOffset.isZero()) return "Real-time";
        return String.format("Simulated (+%dh %dm)", 
            timeOffset.toHours(), 
            timeOffset.toMinutes() % 60);
    }
}