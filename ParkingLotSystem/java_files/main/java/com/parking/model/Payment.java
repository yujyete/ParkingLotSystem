package com.parking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable; 
/**
 * Represents a payment transaction
 */
public class Payment implements Serializable {  
    private static final long serialVersionUID = 1L; 
    private String paymentId;
    private Bill bill;
    private double amount;
    private PaymentMethod paymentMethod;
    private LocalDateTime paymentTime;
    
    public Payment(Bill bill, double amount, PaymentMethod paymentMethod) {
        this.paymentId = generatePaymentId();
        this.bill = bill;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentTime = LocalDateTime.now();
    }
    
    /**
     * Generate unique payment ID
     */
    private String generatePaymentId() {
        return "P-" + System.currentTimeMillis();
    }
    
    /**
     * Process payment
     */
    public boolean processPayment() {
        // In a real system, this would connect to payment gateway
        // For now, we just validate amount
        return amount >= bill.getTotalAmount();
    }
    
    /**
     * Generate receipt
     */
    public String generateReceipt() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder receipt = new StringBuilder();
        
        receipt.append("========== PAYMENT RECEIPT ==========\n");
        receipt.append("Payment ID: ").append(paymentId).append("\n");
        receipt.append("Payment Time: ").append(paymentTime.format(formatter)).append("\n");
        receipt.append("-------------------------------------\n");
        receipt.append(bill.getBillDetails());
        receipt.append("-------------------------------------\n");
        receipt.append("Payment Method: ").append(paymentMethod).append("\n");
        receipt.append("Amount Paid: RM ").append(String.format("%.2f", amount)).append("\n");
        
        double change = amount - bill.getTotalAmount();
        if (change > 0) {
            receipt.append("Change: RM ").append(String.format("%.2f", change)).append("\n");
        }
        
        receipt.append("=====================================\n");
        receipt.append("      Thank you for parking!         \n");
        receipt.append("=====================================\n");
        
        return receipt.toString();
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public Bill getBill() {
        return bill;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }
}
