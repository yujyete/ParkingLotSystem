package com.parking.ui;

import com.parking.model.*;
import com.parking.pattern.*;
import com.parking.service.ParkingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin panel - implements Observer pattern to auto-update
 */
public class AdminPanel extends JPanel implements ParkingObserver {
    private ParkingService parkingService;
    
    private JLabel totalSpotsLabel;
    private JLabel occupiedSpotsLabel;
    private JLabel availableSpotsLabel;
    private JLabel occupancyRateLabel;
    private JLabel revenueLabel;
    
    private JTable floorsTable;
    private DefaultTableModel floorsTableModel;
    
    private JTable vehiclesTable;
    private DefaultTableModel vehiclesTableModel;
    
    private JTable finesTable;
    private DefaultTableModel finesTableModel;
    
    private JComboBox<String> fineSchemeCombo;
    private JButton changeFineSchemeButton;

    //for time skip
    private JSpinner hoursSpinner;
    private JSpinner minutesSpinner;
    private JButton skipTimeButton;
    private JLabel timeStatusLabel;
    
    public AdminPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel - Statistics
        JPanel statsPanel = createStatsPanel();
        add(statsPanel, BorderLayout.NORTH);
        
        // Center panel - Tables
        JPanel tablesPanel = createTablesPanel();
        add(tablesPanel, BorderLayout.CENTER);
        
        // Bottom panel - Combined Fine Scheme + Time Simulation
        JPanel bottomContainer = new JPanel(new GridLayout(2, 1, 0, 10)); // Grid layout with 2 rows
        
        JPanel fineSchemePanel = createFineSchemePanel();
        JPanel simulationPanel = createSimulationPanel(); 
        
        bottomContainer.add(fineSchemePanel);
        bottomContainer.add(simulationPanel);
        
        add(bottomContainer, BorderLayout.SOUTH);
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Parking Lot Statistics"));
        
        totalSpotsLabel = new JLabel("Total Spots: 0");
        occupiedSpotsLabel = new JLabel("Occupied: 0");
        availableSpotsLabel = new JLabel("Available: 0");
        occupancyRateLabel = new JLabel("Occupancy Rate: 0%");
        revenueLabel = new JLabel("Total Revenue: RM 0.00");
        
        Font labelFont = new Font(Font.SANS_SERIF, Font.BOLD, 14);
        totalSpotsLabel.setFont(labelFont);
        occupiedSpotsLabel.setFont(labelFont);
        availableSpotsLabel.setFont(labelFont);
        occupancyRateLabel.setFont(labelFont);
        revenueLabel.setFont(labelFont);
        
        panel.add(totalSpotsLabel);
        panel.add(occupiedSpotsLabel);
        panel.add(availableSpotsLabel);
        panel.add(occupancyRateLabel);
        panel.add(revenueLabel);
        
        return panel;
    }
    
    private JPanel createTablesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        
        // Floors table
        JPanel floorsPanel = new JPanel(new BorderLayout());
        floorsPanel.setBorder(BorderFactory.createTitledBorder("Floor Occupancy"));
        
        String[] floorColumns = {"Floor", "Total", "Occupied", "Available"};
        floorsTableModel = new DefaultTableModel(floorColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        floorsTable = new JTable(floorsTableModel);
        floorsPanel.add(new JScrollPane(floorsTable), BorderLayout.CENTER);
        
        // Vehicles table
        JPanel vehiclesPanel = new JPanel(new BorderLayout());
        vehiclesPanel.setBorder(BorderFactory.createTitledBorder("Currently Parked Vehicles"));
        
        String[] vehicleColumns = {"License Plate", "Type", "Spot"};
        vehiclesTableModel = new DefaultTableModel(vehicleColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehiclesTable = new JTable(vehiclesTableModel);
        vehiclesPanel.add(new JScrollPane(vehiclesTable), BorderLayout.CENTER);
        
        // Fines table
        JPanel finesPanel = new JPanel(new BorderLayout());
        finesPanel.setBorder(BorderFactory.createTitledBorder("Unpaid Fines"));
        
        String[] fineColumns = {"License Plate", "Amount (RM)", "Reason"};
        finesTableModel = new DefaultTableModel(fineColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        finesTable = new JTable(finesTableModel);
        finesPanel.add(new JScrollPane(finesTable), BorderLayout.CENTER);
        
        panel.add(floorsPanel);
        panel.add(vehiclesPanel);
        panel.add(finesPanel);
        
        return panel;
    }
    
    private JPanel createFineSchemePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Fine Scheme Configuration"));
        
        panel.add(new JLabel("Fine Scheme:"));
        
        String[] schemes = {
            "Fixed Fine (RM 50)",
            "Progressive Fine",
            "Hourly Fine (RM 20/hr)"
        };
        fineSchemeCombo = new JComboBox<>(schemes);
        panel.add(fineSchemeCombo);
        
        changeFineSchemeButton = new JButton("Change Fine Scheme");
        changeFineSchemeButton.addActionListener(e -> changeFineScheme());
        panel.add(changeFineSchemeButton);
        
        return panel;
    }
    
    private void changeFineScheme() {
        int selectedIndex = fineSchemeCombo.getSelectedIndex();
        FineStrategy strategy;
        
        switch (selectedIndex) {
            case 0:
                strategy = new FixedFineStrategy();
                break;
            case 1:
                strategy = new ProgressiveFineStrategy();
                break;
            case 2:
                strategy = new HourlyFineStrategy();
                break;
            default:
                strategy = new FixedFineStrategy();
        }
        
        parkingService.setFineStrategy(strategy);
        
        JOptionPane.showMessageDialog(this, 
            "Fine scheme changed to: " + strategy.getSchemeName() + "\n" +
            "This will apply to future parkings only.", 
            "Fine Scheme Changed", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createSimulationPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Time Simulation (Testing Only)"));
        
        panel.add(new JLabel("Skip Forward:"));
        
        // Hours Spinner
        hoursSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 100, 1));
        panel.add(hoursSpinner);
        panel.add(new JLabel("Hours"));
        
        // Minutes Spinner
        minutesSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        panel.add(minutesSpinner);
        panel.add(new JLabel("Mins"));
        
        // Skip Button
        skipTimeButton = new JButton(">> Fast Forward");
        skipTimeButton.setForeground(new Color(0, 100, 0)); // Dark Green text
        skipTimeButton.addActionListener(e -> skipTime());
        panel.add(skipTimeButton);
        
        // Status Label
        timeStatusLabel = new JLabel(" Current Time: Real-time");
        timeStatusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        timeStatusLabel.setForeground(Color.BLUE);
        panel.add(timeStatusLabel);
        
        // Update label immediately
        updateTimeLabel();
        
        return panel;
    }

    private void skipTime() {
        int hours = (Integer) hoursSpinner.getValue();
        int minutes = (Integer) minutesSpinner.getValue();
        
        if (hours == 0 && minutes == 0) return;
        
        // 1. Advance the simulated time
        TimeContext.fastForward(hours, minutes);
        
        // ---------------------------------------------------------
        // ✅ CRITICAL FIX: Run the auditor IMMEDIATELY
        // This forces the Service to look at all cars, calculate the 
        // new "Gap" hours, and generate fines RIGHT NOW.
        // ---------------------------------------------------------
        parkingService.checkForViolations(); 
        
        // 2. Update UI components
        updateTimeLabel();
        updateStatistics();
        updateFloorsTable();
        updateVehiclesTable();
        
        // 3. Refresh the Fines Table to show what we just calculated
        updateFinesTable();
        
        // 4. Notify other panels (Reports, etc.)
        parkingService.getParkingLot().notifyObservers();
        
        JOptionPane.showMessageDialog(this, 
            "Time skipped by " + hours + "h " + minutes + "m.\nViolations checked and fines updated.", 
            "Time Simulation", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updateTimeLabel() {
        timeStatusLabel.setText(" Status: " + TimeContext.getOffsetDescription() + 
            " | " + TimeContext.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
    
    /**
     * Observer pattern - update method called when parking lot state changes
     */
    @Override
    public void update() {
        updateStatistics();
        updateFloorsTable();
        updateVehiclesTable();
        updateFinesTable();
    }
    
    private void updateStatistics() {
        ParkingLot lot = parkingService.getParkingLot();
        
        int total = lot.getTotalSpots();
        int occupied = lot.getOccupiedSpots();
        int available = total - occupied;
        double occupancyRate = lot.getOccupancyRate();
        double revenue = parkingService.getTotalRevenue();
        
        totalSpotsLabel.setText("Total Spots: " + total);
        occupiedSpotsLabel.setText("Occupied: " + occupied);
        availableSpotsLabel.setText("Available: " + available);
        occupancyRateLabel.setText(String.format("Occupancy Rate: %.1f%%", occupancyRate));
        revenueLabel.setText(String.format("Total Revenue: RM %.2f", revenue));
    }
    
    private void updateFloorsTable() {
        floorsTableModel.setRowCount(0);
        
        for (Floor floor : parkingService.getParkingLot().getFloors()) {
            int total = floor.getTotalSpots();
            int occupied = floor.getOccupiedSpots();
            int available = total - occupied;
            
            floorsTableModel.addRow(new Object[]{
                "Floor " + floor.getFloorNumber(),
                total,
                occupied,
                available
            });
        }
    }
    
    private void updateVehiclesTable() {
        vehiclesTableModel.setRowCount(0);
        
        // Get all active tickets
        var tickets = parkingService.getActiveTickets();
        
        for (Ticket ticket : tickets.values()) {
            Vehicle vehicle = ticket.getVehicle();
            ParkingSpot spot = ticket.getSpot();
            
            vehiclesTableModel.addRow(new Object[]{
                vehicle.getLicensePlate(),
                vehicle.getType(),
                spot.getSpotId()
            });
        }
    }
    
    private void updateFinesTable() {
        finesTableModel.setRowCount(0);
        
        // 1. Get all unpaid fines
        List<Fine> allFines = parkingService.getAllUnpaidFines();
        
        // 2. Group by License Plate
        java.util.Map<String, java.util.List<Fine>> groupedFines = new java.util.HashMap<>();
        for (Fine f : allFines) {
            groupedFines.computeIfAbsent(f.getLicensePlate(), k -> new java.util.ArrayList<>()).add(f);
        }
        
        // 3. Create Aggregated Rows
        for (String plate : groupedFines.keySet()) {
            java.util.List<Fine> fines = groupedFines.get(plate);
            
            double totalAmount = 0.0;
            StringBuilder reasons = new StringBuilder();
            
            // Sum up amounts and combine reasons
            for (Fine f : fines) {
                totalAmount += f.getAmount();
                
                if (reasons.length() > 0) reasons.append(", ");
                reasons.append(f.getReason());
            }
            
            // Add ONE clean row per vehicle
            finesTableModel.addRow(new Object[]{
                plate,
                String.format("%.2f", totalAmount),
                reasons.toString()
            });
        }
    }
}
