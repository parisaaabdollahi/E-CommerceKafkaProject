package org.microservice.kafkaproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.event.OrderEvent;
import org.microservice.kafkaproject.event.InventoryEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {
    
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    
    @KafkaListener(topics = "${kafka.topic.orders}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderEvent(@Payload OrderEvent orderEvent,
                                @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("Received order event: {} from topic: {} partition: {} offset: {}", 
                orderEvent.getEventId(), topic, partition, offset);
        
        try {
            switch (orderEvent.getEventType()) {
                case "ORDER_CREATED":
                    handleOrderCreated(orderEvent);
                    break;
                case "ORDER_CONFIRMED":
                    handleOrderConfirmed(orderEvent);
                    break;
                case "ORDER_CANCELLED":
                    handleOrderCancelled(orderEvent);
                    break;
                default:
                    log.warn("Unknown order event type: {}", orderEvent.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing order event: {}", orderEvent.getEventId(), e);
        }
    }
    
    @KafkaListener(topics = "${kafka.topic.inventory}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeInventoryEvent(@Payload InventoryEvent inventoryEvent,
                                    @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                    @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                    @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("Received inventory event: {} from topic: {} partition: {} offset: {}", 
                inventoryEvent.getEventId(), topic, partition, offset);
        
        try {
            switch (inventoryEvent.getEventType()) {
                case "STOCK_UPDATED":
                    handleStockUpdated(inventoryEvent);
                    break;
                case "STOCK_LOW":
                    handleStockLow(inventoryEvent);
                    break;
                case "STOCK_DEPLETED":
                    handleStockDepleted(inventoryEvent);
                    break;
                default:
                    log.warn("Unknown inventory event type: {}", inventoryEvent.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing inventory event: {}", inventoryEvent.getEventId(), e);
        }
    }
    
    private void handleOrderCreated(OrderEvent orderEvent) {
        log.info("Processing order created: {}", orderEvent.getOrderNumber());
        // Update inventory based on order items
        inventoryService.processOrderInventoryUpdate(orderEvent);
        
        // Send confirmation notification
        notificationService.sendOrderConfirmation(orderEvent.getCustomerEmail(), orderEvent.getOrderNumber());
    }
    
    private void handleOrderConfirmed(OrderEvent orderEvent) {
        log.info("Processing order confirmed: {}", orderEvent.getOrderNumber());
        // Additional business logic for confirmed orders
        notificationService.sendOrderStatusUpdate(orderEvent.getCustomerEmail(), 
                orderEvent.getOrderNumber(), "confirmed");
    }
    
    private void handleOrderCancelled(OrderEvent orderEvent) {
        log.info("Processing order cancelled: {}", orderEvent.getOrderNumber());
        // Restore inventory for cancelled orders
        inventoryService.restoreInventoryForCancelledOrder(orderEvent);
        
        // Send cancellation notification
        notificationService.sendOrderCancellation(orderEvent.getCustomerEmail(), orderEvent.getOrderNumber());
    }
    
    private void handleStockUpdated(InventoryEvent inventoryEvent) {
        log.info("Processing stock updated for product: {}", inventoryEvent.getProductId());
        // Update product stock in database
        inventoryService.updateProductStock(inventoryEvent);
    }
    
    private void handleStockLow(InventoryEvent inventoryEvent) {
        log.info("Processing low stock alert for product: {}", inventoryEvent.getProductId());
        // Send low stock notification to admin
        notificationService.sendLowStockAlert(inventoryEvent.getProductId(), inventoryEvent.getProductName());
    }
    
    private void handleStockDepleted(InventoryEvent inventoryEvent) {
        log.info("Processing stock depleted for product: {}", inventoryEvent.getProductId());
        // Send out of stock notification
        notificationService.sendOutOfStockAlert(inventoryEvent.getProductId(), inventoryEvent.getProductName());
    }
} 