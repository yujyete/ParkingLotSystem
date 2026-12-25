package com.parking.database;

import com.parking.model.*;
import com.parking.service.ParkingService;

import java.io.*;
import java.util.*;

/**
 * Handles saving and loading the parking system state.
 */
public class DatabaseManager {
    private static final String DATA_FILE = "parking_data.ser";

    /**
     * SAVES the entire system state to a file.
     */
    public static void saveData(ParkingService service) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            
            // We pack all the important data into a Map
            Map<String, Object> dataStore = new HashMap<>();
            
            dataStore.put("lot", service.getParkingLot());
            dataStore.put("tickets", service.getActiveTickets());
            dataStore.put("fines", service.getFinesMap()); // Uses the getter you added in Step 2
            dataStore.put("revenue", service.getTotalRevenue());
            dataStore.put("records", service.getOverstayRecords());
            
            // Write to file
            oos.writeObject(dataStore);
            System.out.println("✅ Database saved successfully!");
            
        } catch (IOException e) {
            System.err.println("❌ Error saving database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * LOADS the system state from the file.
     */
    @SuppressWarnings("unchecked")
    public static void loadData(ParkingService service) {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            System.out.println("ℹ️ No saved data found. Starting fresh.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            
            // Read the map
            Map<String, Object> dataStore = (Map<String, Object>) ois.readObject();
            
            // Extract the objects
            ParkingLot lot = (ParkingLot) dataStore.get("lot");
            Map<String, Ticket> tickets = (Map<String, Ticket>) dataStore.get("tickets");
            Map<String, List<Fine>> fines = (Map<String, List<Fine>>) dataStore.get("fines");
            double revenue = (double) dataStore.get("revenue");
            Map<String, OverstayRecord> records = (Map<String, OverstayRecord>) dataStore.get("records");
            
            // Inject them back into the Service
            service.restoreState(lot, tickets, fines, revenue, records);
            System.out.println("✅ Database loaded successfully!");
            
        } catch (Exception e) {
            System.err.println("❌ Error loading database: " + e.getMessage());
        }
    }
    
    /**
     * Creates the default empty lot (used if no save file exists)
     */
    public static ParkingLot initializeSampleParkingLot() {
        ParkingLot parkingLot = new ParkingLot("University Parking Lot");
        
        // Create 5 floors
        for (int f = 1; f <= 5; f++) {
            Floor floor = new Floor(f);
            
            // Create 3 rows per floor
            for (int r = 1; r <= 3; r++) {
                ParkingRow row = new ParkingRow(r);
                
                // Create mixed spots
                for (int s = 1; s <= 7; s++) {
                    String spotId = String.format("F%d-R%d-S%d", f, r, s);
                    ParkingSpot spot;
                    
                    if (s <= 2) spot = new CompactSpot(spotId);
                    else if (s <= 5) spot = new RegularSpot(spotId);
                    else if (s == 6) spot = new HandicappedSpot(spotId);
                    else spot = new ReservedSpot(spotId);
                    
                    row.addSpot(spot);
                }
                floor.addRow(row);
            }
            parkingLot.addFloor(floor);
        }
        return parkingLot;
    }
}