package org.microservice.kafkaproject.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.model.Order;
import org.microservice.kafkaproject.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    
    private final OrderService orderService;
    
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerEmail());
        
        try {
            Order order = orderService.createOrder(request.getCustomerEmail(), request.getOrderItems());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/{orderNumber}/confirm")
    public ResponseEntity<Order> confirmOrder(@PathVariable String orderNumber) {
        log.info("Confirming order: {}", orderNumber);
        
        try {
            Order order = orderService.confirmOrder(orderNumber);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Error confirming order: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/{orderNumber}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable String orderNumber) {
        log.info("Cancelling order: {}", orderNumber);
        
        try {
            Order order = orderService.cancelOrder(orderNumber);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Error cancelling order: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{orderNumber}")
    public ResponseEntity<Order> getOrderByNumber(@PathVariable String orderNumber) {
        log.info("Fetching order: {}", orderNumber);
        
        try {
            Order order = orderService.getOrderByNumber(orderNumber);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Error fetching order: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/customer/{customerEmail}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable String customerEmail) {
        log.info("Fetching orders for customer: {}", customerEmail);
        List<Order> orders = orderService.getOrdersByCustomer(customerEmail);
        return ResponseEntity.ok(orders);
    }
    
    // DTOs for request/response
    public static class CreateOrderRequest {
        private String customerEmail;
        private List<OrderService.OrderItemRequest> orderItems;
        
        // Getters and setters
        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
        public List<OrderService.OrderItemRequest> getOrderItems() { return orderItems; }
        public void setOrderItems(List<OrderService.OrderItemRequest> orderItems) { this.orderItems = orderItems; }
    }
} 