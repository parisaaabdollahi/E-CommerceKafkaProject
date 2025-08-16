package org.microservice.kafkaproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.event.OrderEvent;
import org.microservice.kafkaproject.model.Order;
import org.microservice.kafkaproject.model.OrderItem;
import org.microservice.kafkaproject.model.Product;
import org.microservice.kafkaproject.repository.OrderRepository;
import org.microservice.kafkaproject.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final KafkaProducerService kafkaProducerService;
    
    @Transactional
    public Order createOrder(String customerEmail, List<OrderItemRequest> orderItems) {
        log.info("Creating order for customer: {}", customerEmail);
        
        // Validate products and calculate total
        List<OrderItem> items = orderItems.stream()
                .map(itemRequest -> {
                    Product product = productRepository.findById(itemRequest.getProductId())
                            .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));
                    
                    if (product.getStockQuantity() < itemRequest.getQuantity()) {
                        throw new RuntimeException("Insufficient stock for product: " + product.getName());
                    }
                    
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProduct(product);
                    orderItem.setQuantity(itemRequest.getQuantity());
                    orderItem.setUnitPrice(product.getPrice());
                    orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
                    
                    return orderItem;
                })
                .collect(Collectors.toList());
        
        // Calculate total amount
        BigDecimal totalAmount = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerEmail(customerEmail);
        order.setTotalAmount(totalAmount);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setOrderItems(items);
        
        // Set order reference in items
        items.forEach(item -> item.setOrder(order));
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully: {}", savedOrder.getOrderNumber());
        
        // Send Kafka event
        OrderEvent orderEvent = createOrderEvent(savedOrder, "ORDER_CREATED");
        kafkaProducerService.sendOrderEvent(orderEvent);
        
        return savedOrder;
    }
    
    @Transactional
    public Order confirmOrder(String orderNumber) {
        log.info("Confirming order: {}", orderNumber);
        
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
        
        order.setStatus(Order.OrderStatus.CONFIRMED);
        Order savedOrder = orderRepository.save(order);
        
        // Send Kafka event
        OrderEvent orderEvent = createOrderEvent(savedOrder, "ORDER_CONFIRMED");
        kafkaProducerService.sendOrderEvent(orderEvent);
        
        return savedOrder;
    }
    
    @Transactional
    public Order cancelOrder(String orderNumber) {
        log.info("Cancelling order: {}", orderNumber);
        
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
        
        // Send Kafka event
        OrderEvent orderEvent = createOrderEvent(savedOrder, "ORDER_CANCELLED");
        kafkaProducerService.sendOrderEvent(orderEvent);
        
        return savedOrder;
    }
    
    public List<Order> getOrdersByCustomer(String customerEmail) {
        return orderRepository.findByCustomerEmail(customerEmail);
    }
    
    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
    }
    
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private OrderEvent createOrderEvent(Order order, String eventType) {
        OrderEvent orderEvent = new OrderEvent();
        orderEvent.setEventType(eventType);
        orderEvent.setOrderNumber(order.getOrderNumber());
        orderEvent.setCustomerEmail(order.getCustomerEmail());
        orderEvent.setTotalAmount(order.getTotalAmount());
        orderEvent.setTimestamp(LocalDateTime.now());
        
        List<OrderEvent.OrderItemEvent> itemEvents = order.getOrderItems().stream()
                .map(item -> new OrderEvent.OrderItemEvent(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()
                ))
                .collect(Collectors.toList());
        
        orderEvent.setOrderItems(itemEvents);
        return orderEvent;
    }
    
    // DTO for order item requests
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
        
        // Getters and setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
} 