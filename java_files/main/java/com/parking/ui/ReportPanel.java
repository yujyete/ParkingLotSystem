package com.parking.ui;

import com.parking.model.*;
import com.parking.pattern.ParkingObserver;
import com.parking.service.ParkingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Report panel - implements Observer pattern to auto-update
 */
public class ReportPanel extends JPanel implements ParkingObserver {
    private ParkingService parkingService;
    
    private JTextArea reportArea;
    private JTable vehiclesTable;
    private DefaultTableModel vehiclesTableModel;
    
    public ReportPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel - Summary report
        JPanel summaryPanel = createSummaryPanel();
        add(summaryPanel, BorderLayout.NORTH);
        
        // Bottom panel - Vehicle details table
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }
    
    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Summary Report"));
        
        reportArea = new JTextArea(12, 80);
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Currently Parked Vehicles Details"));
        
        String[] columns = {"License Plate", "Type", "Spot", "Entry Time", "Duration (hrs)"};
        vehiclesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        vehiclesTable = new JTable(vehiclesTableModel);
        JScrollPane scrollPane = new JScrollPane(vehiclesTable);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Observer pattern - update method called when parking lot state changes
     */
    @Override
    public void update() {
        updateSummaryReport();
        updateVehiclesTable();
    }
    
    private void updateSummaryReport() {
        StringBuilder report = new StringBuilder();
        ParkingLot lot = parkingService.getParkingLot();
        
        report.append("============ PARKING LOT REPORT ============\n\n");
        
        // Occupancy Report
        report.append("--- OCCUPANCY REPORT ---\n");
        report.append(String.format("Total Spots: %d\n", lot.getTotalSpots()));
        report.append(String.format("Occupied Spots: %d\n", lot.getOccupiedSpots()));
        report.append(String.format("Available Spots: %d\n", 
            lot.getTotalSpots() - lot.getOccupiedSpots()));
        report.append(String.format("Occupancy Rate: %.1f%%\n\n", lot.getOccupancyRate()));
        
        // Floor breakdown
        report.append("Floor Breakdown:\n");
        for (Floor floor : lot.getFloors()) {
            int total = floor.getTotalSpots();
            int occupied = floor.getOccupiedSpots();
            double rate = total > 0 ? (occupied * 100.0 / total) : 0.0;
            report.append(String.format("  Floor %d: %d/%d occupied (%.1f%%)\n", 
                floor.getFloorNumber(), occupied, total, rate));
        }
        report.append("\n");
        
        // Revenue Report
        report.append("--- REVENUE REPORT ---\n");
        report.append(String.format("Total Revenue Collected: RM %.2f\n", 
            parkingService.getTotalRevenue()));
        
        // Fine report
        List<Fine> unpaidFines = parkingService.getAllUnpaidFines();
        double unpaidTotal = unpaidFines.stream()
                .mapToDouble(Fine::getAmount)
                .sum();
        report.append(String.format("Unpaid Fines: %d (Total: RM %.2f)\n\n", 
            unpaidFines.size(), unpaidTotal));
        
        // Currently parked vehicles
        Map<String, Ticket> activeTickets = parkingService.getActiveTickets();
        report.append("--- CURRENTLY PARKED VEHICLES ---\n");
        report.append(String.format("Total Vehicles: %d\n", activeTickets.size()));
        
        // Count by vehicle type
        // Count by vehicle type
        long motorcycles = activeTickets.values().stream()
                .filter(t -> t.getVehicle().getType() == VehicleType.MOTORCYCLE)
                .count();
        
        long cars = activeTickets.values().stream()
                .filter(t -> t.getVehicle().getType() == VehicleType.CAR)
                .count();
        
        long suvs = activeTickets.values().stream()
                .filter(t -> t.getVehicle().getType() == VehicleType.SUV)
                .count();

        // Count handicapped vehicles using the FLAG
        long handicapped = activeTickets.values().stream()
                .filter(t -> t.getVehicle().isHandicapped()) 
                .count();
        
        report.append(String.format("  Motorcycles: %d\n", motorcycles));
        report.append(String.format("  Cars: %d\n", cars));
        report.append(String.format("  SUVs: %d\n", suvs));
        report.append(String.format("  Handicapped Vehicles: %d\n", handicapped));
        
        report.append("\n=============================================\n");
        
        reportArea.setText(report.toString());
    }
    
    private void updateVehiclesTable() {
        vehiclesTableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        Map<String, Ticket> activeTickets = parkingService.getActiveTickets();
        
        for (Ticket ticket : activeTickets.values()) {
            Vehicle vehicle = ticket.getVehicle();
            ParkingSpot spot = ticket.getSpot();
            
            // Calculate current duration
            long minutes = java.time.temporal.ChronoUnit.MINUTES.between(
                ticket.getEntryTime(), 
                TimeContext.now()
            );
            long hours = (long) Math.ceil(minutes / 60.0);
            
            vehiclesTableModel.addRow(new Object[]{
                vehicle.getLicensePlate(),
                vehicle.getType(),
                spot.getSpotId(),
                ticket.getEntryTime().format(formatter),
                hours
            });
        }
    }
}
