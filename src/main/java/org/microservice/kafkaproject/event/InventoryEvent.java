package org.microservice.kafkaproject.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryEvent {
    
    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private Long productId;
    private String productName;
    private Integer quantityChange;
    private Integer newStockLevel;
    private String reason;
    
    public enum EventType {
        STOCK_UPDATED, STOCK_LOW, STOCK_DEPLETED, STOCK_RESTORED
    }
} 