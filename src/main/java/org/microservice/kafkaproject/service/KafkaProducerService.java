package org.microservice.kafkaproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.event.OrderEvent;
import org.microservice.kafkaproject.event.InventoryEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${kafka.topic.orders}")
    private String ordersTopic;
    
    @Value("${kafka.topic.inventory}")
    private String inventoryTopic;
    
    @Value("${kafka.topic.notifications}")
    private String notificationsTopic;
    
    public CompletableFuture<SendResult<String, Object>> sendOrderEvent(OrderEvent orderEvent) {
        orderEvent.setEventId(UUID.randomUUID().toString());
        orderEvent.setTimestamp(java.time.LocalDateTime.now());
        
        log.info("Sending order event: {} to topic: {}", orderEvent.getEventId(), ordersTopic);
        
        return kafkaTemplate.send(ordersTopic, orderEvent.getOrderNumber(), orderEvent)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Order event sent successfully: {} to partition: {} with offset: {}", 
                                orderEvent.getEventId(), result.getRecordMetadata().partition(), 
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to send order event: {}", orderEvent.getEventId(), ex);
                    }
                });
    }
    
    public CompletableFuture<SendResult<String, Object>> sendInventoryEvent(InventoryEvent inventoryEvent) {
        inventoryEvent.setEventId(UUID.randomUUID().toString());
        inventoryEvent.setTimestamp(java.time.LocalDateTime.now());
        
        log.info("Sending inventory event: {} to topic: {}", inventoryEvent.getEventId(), inventoryTopic);
        
        return kafkaTemplate.send(inventoryTopic, inventoryEvent.getProductId().toString(), inventoryEvent)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Inventory event sent successfully: {} to partition: {} with offset: {}", 
                                inventoryEvent.getEventId(), result.getRecordMetadata().partition(), 
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to send inventory event: {}", inventoryEvent.getEventId(), ex);
                    }
                });
    }
    
    public CompletableFuture<SendResult<String, Object>> sendNotification(String message, String customerEmail) {
        String notificationId = UUID.randomUUID().toString();
        log.info("Sending notification: {} to topic: {}", notificationId, notificationsTopic);
        
        return kafkaTemplate.send(notificationsTopic, customerEmail, message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Notification sent successfully: {} to partition: {} with offset: {}", 
                                notificationId, result.getRecordMetadata().partition(), 
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to send notification: {}", notificationId, ex);
                    }
                });
    }
} 