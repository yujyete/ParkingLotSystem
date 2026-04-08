package com.parking.ui;

import com.parking.model.*;
import com.parking.service.ParkingService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Panel for vehicle entry operations
 */
public class EntryPanel extends JPanel {
    private ParkingService parkingService;

    private JTextField licensePlateField;
    private JComboBox<VehicleType> vehicleTypeCombo;
    private JCheckBox handicappedCheckBox;
    private JCheckBox vipCheckBox;
    private JButton searchSpotsButton;
    private JButton parkButton;

    private JTable spotsTable;
    private DefaultTableModel tableModel;
    private JTextArea resultArea;

    private List<ParkingSpot> availableSpots;

    public EntryPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Input panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);

        // Table panel
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Result panel
        JPanel resultPanel = createResultPanel();
        add(resultPanel, BorderLayout.SOUTH);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Vehicle Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // License plate
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("License Plate:"), gbc);

        gbc.gridx = 1;
        licensePlateField = new JTextField(15);
        panel.add(licensePlateField, gbc);

        // Vehicle type
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Vehicle Type:"), gbc);

        gbc.gridx = 1;
        vehicleTypeCombo = new JComboBox<>(new VehicleType[] {
                VehicleType.MOTORCYCLE, VehicleType.CAR, VehicleType.SUV
        });
        panel.add(vehicleTypeCombo, gbc);

        // Handicapped checkbox
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        handicappedCheckBox = new JCheckBox("Handicapped Card Holder");
        panel.add(handicappedCheckBox, gbc);

        // VIP checkbox
        gbc.gridx = 1;
        gbc.gridy = 2;
        vipCheckBox = new JCheckBox("VIP Customer");
        panel.add(vipCheckBox, gbc);

        // Search button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        searchSpotsButton = new JButton("Search Available Spots");
        searchSpotsButton.addActionListener(e -> searchAvailableSpots());
        panel.add(searchSpotsButton, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Available Parking Spots"));

        // Create table
        String[] columns = { "Spot ID", "Type", "Hourly Rate (RM)" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        spotsTable = new JTable(tableModel);
        spotsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(spotsTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        // Park button
        parkButton = new JButton("Park Vehicle in Selected Spot");
        parkButton.setEnabled(false);
        parkButton.addActionListener(e -> parkVehicle());
        panel.add(parkButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Result"));

        resultArea = new JTextArea(8, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void searchAvailableSpots() {
        String licensePlate = licensePlateField.getText().trim();
        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter license plate number", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 1. Get the real type (Car, Moto, SUV)
        VehicleType selectedType = (VehicleType) vehicleTypeCombo.getSelectedItem();
        
        // 2. Get the flag
        boolean isHandicapped = handicappedCheckBox.isSelected();
        
        
        // 3. Find spots using the new Service method that accepts the flag
        availableSpots = parkingService.findAvailableSpots(selectedType, isHandicapped);
        
        // 4. Filter logic (as discussed previously)
        availableSpots.removeIf(spot -> {
            // ... (Use the filtering logic I provided in the previous step) ...
            if (spot.getType() == SpotType.HANDICAPPED) return !isHandicapped;
            if (spot.getType() == SpotType.COMPACT) return selectedType == VehicleType.SUV;
            if (spot.getType() == SpotType.REGULAR) return selectedType == VehicleType.MOTORCYCLE;
            return false;
        });
        
        // Update table...
        tableModel.setRowCount(0);
        for (ParkingSpot spot : availableSpots) {
            tableModel.addRow(new Object[]{
                spot.getSpotId(),
                spot.getType(),
                String.format("%.2f", spot.getHourlyRate())
            });
        }
        
        parkButton.setEnabled(!availableSpots.isEmpty());
        if (availableSpots.isEmpty()) {
            resultArea.setText("No allowed spots found for this vehicle configuration.");
        } else {
            resultArea.setText("Found " + availableSpots.size() + " spots.");
        }
    }

    private void parkVehicle() {
    int selectedRow = spotsTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a parking spot", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String licensePlate = licensePlateField.getText().trim().toUpperCase();
    if (licensePlate.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Enter license plate", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    VehicleType vehicleType = (VehicleType) vehicleTypeCombo.getSelectedItem();
    boolean isHandicapped = handicappedCheckBox.isSelected();
    boolean isVIP = vipCheckBox.isSelected();
    
    ParkingSpot selectedSpot = availableSpots.get(selectedRow);

    try {
        // 1. Create Vehicle
        Vehicle vehicle;
        switch (vehicleType) {
            case MOTORCYCLE: vehicle = new Motorcycle(licensePlate); break;
            case SUV:        vehicle = new SUV(licensePlate); break;
            default:         vehicle = new Car(licensePlate); break;
        }

        // 2. Set Flags
        vehicle.setHandicapped(isHandicapped);
        vehicle.setVIP(isVIP);
        
        // 3. Reserved Spot Warning
        if (selectedSpot.getType() == SpotType.RESERVED && !isVIP) {
             int response = JOptionPane.showConfirmDialog(this,
                "⚠️ You are parking in a RESERVED spot but are not a VIP.\n" +
                "A RM 50.00 FINE will be charged upon exit.\n\nProceed?",
                "Confirm Fine", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
             if (response != JOptionPane.YES_OPTION) return;
        }

        // 4. Park
        Ticket ticket = parkingService.enterVehicle(vehicle, selectedSpot.getSpotId());
        
        resultArea.setText(ticket.getTicketInfo());
        licensePlateField.setText("");
        tableModel.setRowCount(0);
        parkButton.setEnabled(false);
        JOptionPane.showMessageDialog(this, "Vehicle parked successfully!");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
}
