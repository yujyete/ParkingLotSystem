package com.parking.service;

import com.parking.model.*;
import com.parking.pattern.FineStrategy;
import com.parking.pattern.FixedFineStrategy;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class ParkingService {
    private ParkingLot parkingLot;
    private Map<String, Ticket> activeTickets;
    private Map<String, List<Fine>> finesByPlate;
    private FineStrategy currentFineStrategy;
    private double totalRevenue;
    
    // ✅ The Single Source of Truth for DB Persistence
    // We use this to retrieve 'lastFinedHour'
    private Map<String, OverstayRecord> overstayRecords; 

    public ParkingService(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
        this.activeTickets = new HashMap<>();
        this.finesByPlate = new HashMap<>();
        this.overstayRecords = new HashMap<>();
        this.currentFineStrategy = new FixedFineStrategy(); // Default [cite: 268]
        this.totalRevenue = 0.0;
    }

    /**
     * ✅ SYSTEM AUDITOR
     * Checks all vehicles. Call this from AdminPanel after skipping time.
     */
    public void checkForViolations() {
        boolean finesCreated = false;
        
        for (Ticket ticket : activeTickets.values()) {
            if (checkOverstay(ticket)) finesCreated = true;
            if (checkIllegalParking(ticket)) finesCreated = true;
        }
        
        if (finesCreated) {
            parkingLot.notifyObservers();
        }
    }

    /**
     * ✅ ROBUST "FORWARD-ONLY" LOGIC
     * Iterates through the new time slice hour-by-hour.
     */
    /**
     * ✅ ROBUST "FORWARD-ONLY" LOGIC WITH MERGING
     * Iterates through new hours and MERGES fines to avoid table clutter.
     */
    private boolean checkOverstay(Ticket ticket) {
        String plate = ticket.getVehicle().getLicensePlate().toUpperCase();
        
        // 1. Calculate Duration
        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(ticket.getEntryTime(), TimeContext.now());
        long currentDuration = (long) Math.ceil(minutes / 60.0);
        
        if (currentDuration <= 24) return false; // Grace period
        
        int currentOverstayTotal = (int) (currentDuration - 24);
        
        // Retrieve Last Fined Hour
        OverstayRecord record = overstayRecords.get(plate);
        int lastHour = (record != null) ? record.getLastFinedHour() : 0;
        
        if (currentOverstayTotal <= lastHour) return false;
        
        // 2. Calculate the New Amount
        double fineToAdd = 0.0;
        
        for (int h = lastHour + 1; h <= currentOverstayTotal; h++) {
            double costAtCurrent = currentFineStrategy.calculateFine(h);
            double costAtPrevious = currentFineStrategy.calculateFine(h - 1);
            fineToAdd += (costAtCurrent - costAtPrevious);
        }

        // 3. Apply Fine (With Merge Logic)
        if (fineToAdd > 0) {
            String currentScheme = currentFineStrategy.getSchemeName();
            int newHoursSlice = currentOverstayTotal - lastHour;
            
            // ✅ CHECK FOR EXISTING FINE TO MERGE
            List<Fine> existingFines = getUnpaidFines(plate);
            Fine existingFine = existingFines.stream()
                .filter(f -> f.getReason().contains(currentScheme)) // Find fine of same type
                .findFirst()
                .orElse(null);

            if (existingFine != null) {
                // UPDATE existing fine instead of creating new one
                double newTotal = existingFine.getAmount() + fineToAdd;
                existingFine.adjustAmount(newTotal, "Added +" + newHoursSlice + "h");
            } else {
                // CREATE new fine if none exists for this strategy
                String reason = String.format("Overstay (%s)", currentScheme);
                Fine newFine = new Fine(plate, fineToAdd, reason);
                addFine(plate, newFine);
            }
            
            // Update Checkpoint
            updateDbRecord(plate, currentOverstayTotal, fineToAdd);
            return true;
        }
        
        updateDbRecord(plate, currentOverstayTotal, 0.0);
        return false;
    }

    /**
     * ✅ CHECK ILLEGAL PARKING (Reserved Spots)
     * Catches non-VIPs immediately during time skip or audit.
     */
    private boolean checkIllegalParking(Ticket ticket) {
        // Only check Reserved spots [cite: 212]
        if (ticket.getSpot().getType() != SpotType.RESERVED) return false;
        // VIPs are allowed [cite: 241]
        if (ticket.getVehicle().isVIP()) return false;
        
        String plate = ticket.getVehicle().getLicensePlate().toUpperCase();
        
        // Check duplicate fine to avoid spamming every hour
        List<Fine> existing = getUnpaidFines(plate);
        boolean alreadyFined = existing.stream().anyMatch(f -> f.getReason().contains("Reserved Violation"));
        
        if (!alreadyFined) {
            addFine(plate, new Fine(plate, 50.0, "Reserved Violation"));
            return true;
        }
        return false;
    }

    // --- Standard Methods (Matching Provided Codebase) ---
    
    public Ticket enterVehicle(Vehicle vehicle, String spotId) throws Exception {
        if (activeTickets.containsKey(vehicle.getLicensePlate().toUpperCase())) 
            throw new Exception("Vehicle " + vehicle.getLicensePlate() + " is already inside!");
            
        ParkingSpot spot = parkingLot.findSpotById(spotId);
        if (spot == null || !spot.isAvailable()) throw new Exception("Spot unavailable");
        if (!spot.canFitVehicle(vehicle)) throw new Exception("Vehicle cannot fit in this spot type.");

        LocalDateTime entryTime = TimeContext.now();
        vehicle.setEntryTime(entryTime);
        spot.assignVehicle(vehicle);

        Ticket ticket = new Ticket(vehicle, spot, entryTime);
        activeTickets.put(vehicle.getLicensePlate().toUpperCase(), ticket);
        parkingLot.notifyObservers(); // [cite: 157]
        return ticket;
    }

    public Bill exitVehicle(String licensePlate) throws Exception {
        String plate = licensePlate.toUpperCase();
        Ticket ticket = activeTickets.get(plate);
        if (ticket == null) throw new Exception("Ticket not found for: " + plate);

        // Final audit before billing
        checkOverstay(ticket); 
        checkIllegalParking(ticket);
        
        Bill bill = new Bill(ticket, TimeContext.now());
        // Add all fines (Overstay + Reserved)
        bill.addFines(getUnpaidFines(plate));
        return bill;
    }

    public void completeExit(String licensePlate) {
        String plate = licensePlate.toUpperCase();
        Ticket ticket = activeTickets.remove(plate);
        if (ticket != null) {
            overstayRecords.remove(plate); // Clean up record
            ticket.getSpot().removeVehicle();
            parkingLot.notifyObservers();
        }
    }

    // --- Helpers ---

    public void addFine(String licensePlate, Fine fine) {
        finesByPlate.computeIfAbsent(licensePlate, k -> new ArrayList<>()).add(fine);
    }

    public List<Fine> getUnpaidFines(String licensePlate) {
        return finesByPlate.getOrDefault(licensePlate, new ArrayList<>())
                .stream().filter(f -> !f.isPaid()).collect(Collectors.toList());
    }

    public List<Fine> getAllUnpaidFines() {
        List<Fine> all = new ArrayList<>();
        for (List<Fine> list : finesByPlate.values()) {
            all.addAll(list.stream().filter(f -> !f.isPaid()).collect(Collectors.toList()));
        }
        return all;
    }

    public void markFinesAsPaid(List<Fine> fines) {
        for (Fine f : fines) f.markAsPaid();
    }

    public void setFineStrategy(FineStrategy strategy) { 
        this.currentFineStrategy = strategy; 
    }
    
    // UI Helpers [cite: 314]
    public List<ParkingSpot> findAvailableSpots(VehicleType v, boolean h) { 
        return parkingLot.findAvailableSpots(v, h); 
    }
    
    public List<ParkingSpot> findAvailableSpots(VehicleType v) { 
        return parkingLot.findAvailableSpots(v, false); 
    }
    
    // Getters
    public ParkingLot getParkingLot() { return parkingLot; }
    public Map<String, Ticket> getActiveTickets() { return activeTickets; }
    public double getTotalRevenue() { return totalRevenue; }
    public void addRevenue(double amount) { this.totalRevenue += amount; }
    public Map<String, OverstayRecord> getOverstayRecords() { return overstayRecords; }
    
    // --- DB Compatibility & Persistence ---
    
    private void updateDbRecord(String plate, int hour, double amountToAdd) {
        OverstayRecord record = overstayRecords.get(plate);
        if (record == null) {
            record = new OverstayRecord(hour, amountToAdd, currentFineStrategy);
            overstayRecords.put(plate, record);
        } else {
            record.setLastFinedHour(hour);
            // We just track total accumulation here for DB records, though logic uses LastHour
            record.setTotalFinedAmount(record.getTotalFinedAmount() + amountToAdd);
            record.setLastStrategy(currentFineStrategy);
        }
    }
    
    // Required by DatabaseManager.java [cite: 316]
    public void restoreState(ParkingLot lot, Map<String, Ticket> tickets, Map<String, List<Fine>> fines, double revenue, Map<String, OverstayRecord> records) {
        this.parkingLot = lot;
        this.activeTickets = tickets;
        this.finesByPlate = fines;
        this.totalRevenue = revenue;
        this.overstayRecords = records;
    }

    public Map<String, List<Fine>> getFinesMap() { 
        return finesByPlate; 
    }
}