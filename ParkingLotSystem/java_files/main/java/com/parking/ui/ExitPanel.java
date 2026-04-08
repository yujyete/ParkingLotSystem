package com.parking.ui;

import com.parking.model.*;
import com.parking.service.ParkingService;
import com.parking.service.PaymentService;

import javax.swing.*;
import java.awt.*;

/**
 * Panel for vehicle exit and payment operations
 */
public class ExitPanel extends JPanel {
    private ParkingService parkingService;
    private PaymentService paymentService;
    
    private JTextField licensePlateField;
    private JButton calculateBillButton;
    private JTextArea billArea;
    
    private JComboBox<PaymentMethod> paymentMethodCombo;
    private JTextField amountField;
    private JButton processPaymentButton;
    private JTextArea receiptArea;
    
    private Bill currentBill;
    
    public ExitPanel(ParkingService parkingService, PaymentService paymentService) {
        this.parkingService = parkingService;
        this.paymentService = paymentService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Left panel - Bill calculation
        JPanel leftPanel = createBillPanel();
        add(leftPanel, BorderLayout.WEST);
        
        // Right panel - Payment processing
        JPanel rightPanel = createPaymentPanel();
        add(rightPanel, BorderLayout.EAST);
    }
    
    private JPanel createBillPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Exit Vehicle"));
        panel.setPreferredSize(new Dimension(450, 600));
        
        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("License Plate:"), gbc);
        
        gbc.gridx = 1;
        licensePlateField = new JTextField(15);
        inputPanel.add(licensePlateField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        calculateBillButton = new JButton("Calculate Bill");
        calculateBillButton.addActionListener(e -> calculateBill());
        inputPanel.add(calculateBillButton, gbc);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        // Bill area
        billArea = new JTextArea(30, 40);
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(billArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createPaymentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Process Payment"));
        panel.setPreferredSize(new Dimension(450, 600));
        
        // Payment input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Payment Method:"), gbc);
        
        gbc.gridx = 1;
        paymentMethodCombo = new JComboBox<>(PaymentMethod.values());
        inputPanel.add(paymentMethodCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Amount (RM):"), gbc);
        
        gbc.gridx = 1;
        amountField = new JTextField(15);
        inputPanel.add(amountField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        processPaymentButton = new JButton("Process Payment");
        processPaymentButton.setEnabled(false);
        processPaymentButton.addActionListener(e -> processPayment());
        inputPanel.add(processPaymentButton, gbc);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        // Receipt area
        receiptArea = new JTextArea(30, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void calculateBill() {
        String licensePlate = licensePlateField.getText().trim();
        
        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter license plate number", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            currentBill = parkingService.exitVehicle(licensePlate);
            billArea.setText(currentBill.getBillDetails());
            
            // Enable payment
            processPaymentButton.setEnabled(true);
            amountField.setText(String.format("%.2f", currentBill.getTotalAmount()));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Exit Error", 
                JOptionPane.ERROR_MESSAGE);
            currentBill = null;
            processPaymentButton.setEnabled(false);
        }
    }
    
    private void processPayment() {
        if (currentBill == null) {
            JOptionPane.showMessageDialog(this, 
                "Please calculate bill first", 
                "Payment Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            PaymentMethod method = (PaymentMethod) paymentMethodCombo.getSelectedItem();
            
            Payment payment;
            if (method == PaymentMethod.CASH) {
                payment = paymentService.processCashPayment(currentBill, amount);
            } else {
                payment = paymentService.processCardPayment(currentBill, amount);
            }
            
            // Complete exit
            String licensePlate = licensePlateField.getText().trim();
            parkingService.completeExit(licensePlate);
            
            // Display receipt
            receiptArea.setText(payment.generateReceipt());
            
            JOptionPane.showMessageDialog(this, 
                "Payment processed successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Clear form
            licensePlateField.setText("");
            billArea.setText("");
            amountField.setText("");
            processPaymentButton.setEnabled(false);
            currentBill = null;
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid amount", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Payment Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
