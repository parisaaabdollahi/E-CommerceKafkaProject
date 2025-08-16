package org.microservice.kafkaproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    public void sendOrderConfirmation(String customerEmail, String orderNumber) {
        log.info("Sending order confirmation to: {} for order: {}", customerEmail, orderNumber);
        // In a real application, this would integrate with email service, SMS, or push notifications
        // For now, we'll just log the notification
        String message = String.format("Order %s has been confirmed. Thank you for your purchase!", orderNumber);
        log.info("NOTIFICATION [{}]: {}", customerEmail, message);
    }
    
    public void sendOrderStatusUpdate(String customerEmail, String orderNumber, String status) {
        log.info("Sending order status update to: {} for order: {} - Status: {}", 
                customerEmail, orderNumber, status);
        
        String message = String.format("Your order %s status has been updated to: %s", orderNumber, status);
        log.info("NOTIFICATION [{}]: {}", customerEmail, message);
    }
    
    public void sendOrderCancellation(String customerEmail, String orderNumber) {
        log.info("Sending order cancellation to: {} for order: {}", customerEmail, orderNumber);
        
        String message = String.format("Order %s has been cancelled. Your payment will be refunded.", orderNumber);
        log.info("NOTIFICATION [{}]: {}", customerEmail, message);
    }
    
    public void sendLowStockAlert(Long productId, String productName) {
        log.info("Sending low stock alert for product: {} ({})", productName, productId);
        
        String message = String.format("Product %s (ID: %d) is running low on stock!", productName, productId);
        log.info("ADMIN ALERT: {}", message);
    }
    
    public void sendOutOfStockAlert(Long productId, String productName) {
        log.info("Sending out of stock alert for product: {} ({})", productName, productId);
        
        String message = String.format("Product %s (ID: %d) is now out of stock!", productName, productId);
        log.info("ADMIN ALERT: {}", message);
    }
} 