package com.parking.ui;

import com.parking.database.DatabaseManager;
import com.parking.model.ParkingLot;
import com.parking.pattern.ParkingObserver;
import com.parking.service.ParkingService;
import com.parking.service.PaymentService;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window with tabbed interface
 */
public class MainWindow extends JFrame {
    private ParkingService parkingService;
    private PaymentService paymentService;
    
    private JTabbedPane tabbedPane;
    private EntryPanel entryPanel;
    private ExitPanel exitPanel;
    private AdminPanel adminPanel;
    private ReportPanel reportPanel;
    
    public MainWindow() {
        initializeSystem();
    }
    
    /**
     * Initialize services, database, and user interface in the correct order
     */
    private void initializeSystem() {
        // 1. Basic Window Setup
        setTitle("Parking Lot Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // 2. Initialize Services (Start with default/empty state)
        ParkingLot parkingLot = DatabaseManager.initializeSampleParkingLot();
        parkingService = new ParkingService(parkingLot);
        paymentService = new PaymentService(parkingService);
        
        // 3. LOAD DATA (Critical Fix)
        // This overwrites the default lot with the saved one from the file (if it exists)
        DatabaseManager.loadData(parkingService);
        
        // 4. Create UI Panels
        entryPanel = new EntryPanel(parkingService);
        exitPanel = new ExitPanel(parkingService, paymentService);
        adminPanel = new AdminPanel(parkingService);
        reportPanel = new ReportPanel(parkingService);
        
        // 5. ATTACH OBSERVERS (Critical Fix)
        // We must attach to the lot that is CURRENTLY inside the service.
        // If data was loaded, this is a DIFFERENT object than the 'parkingLot' var above.
        ParkingLot currentLot = parkingService.getParkingLot();
        currentLot.attach(adminPanel);
        currentLot.attach(reportPanel);
        
        // 6. Setup Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Vehicle Entry", entryPanel);
        tabbedPane.addTab("Vehicle Exit", exitPanel);
        tabbedPane.addTab("Admin Panel", adminPanel);
        tabbedPane.addTab("Reports", reportPanel);
        
        // Add to frame
        add(tabbedPane);
        
        // 7. Initial Update to populate tables
        adminPanel.update();
        reportPanel.update();
        
        // 8. AUTO-SAVE ON EXIT (Critical Fix)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("💾 Saving database...");
            DatabaseManager.saveData(parkingService);
        }));
    }
    
    public static void main(String[] args) {
        // Use system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and show window
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}