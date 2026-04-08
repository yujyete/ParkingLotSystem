package com.parking.service;

import com.parking.model.Bill;
import com.parking.model.Payment;
import com.parking.model.PaymentMethod;

/**
 * Service class for handling payments
 */
public class PaymentService {
    private ParkingService parkingService;
    
    public PaymentService(ParkingService parkingService) {
        this.parkingService = parkingService;
    }
    
    /**
     * Process cash payment
     */
    public Payment processCashPayment(Bill bill, double amount) throws Exception {
        if (amount < bill.getTotalAmount()) {
            throw new Exception("Insufficient payment amount");
        }
        
        Payment payment = new Payment(bill, amount, PaymentMethod.CASH);
        
        if (payment.processPayment()) {
            // Mark fines as paid
            parkingService.markFinesAsPaid(bill.getFines());
            
            // Add to revenue
            parkingService.addRevenue(bill.getTotalAmount());
            
            return payment;
        }
        
        throw new Exception("Payment processing failed");
    }
    
    /**
     * Process card payment
     */
    public Payment processCardPayment(Bill bill, double amount) throws Exception {
        // In real system, would validate with payment gateway
        if (amount < bill.getTotalAmount()) {
            throw new Exception("Insufficient payment amount");
        }
        
        Payment payment = new Payment(bill, amount, PaymentMethod.CARD);
        
        if (payment.processPayment()) {
            // Mark fines as paid
            parkingService.markFinesAsPaid(bill.getFines());
            
            // Add to revenue
            parkingService.addRevenue(bill.getTotalAmount());
            
            return payment;
        }
        
        throw new Exception("Payment processing failed");
    }
    
    /**
     * Generate receipt from payment
     */
    public String generateReceipt(Payment payment) {
        return payment.generateReceipt();
    }
}
