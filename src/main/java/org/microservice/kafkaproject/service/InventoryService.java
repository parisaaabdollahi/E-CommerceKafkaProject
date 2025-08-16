package org.microservice.kafkaproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.event.OrderEvent;
import org.microservice.kafkaproject.event.InventoryEvent;
import org.microservice.kafkaproject.model.Product;
import org.microservice.kafkaproject.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    
    private final ProductRepository productRepository;
    
    public void processOrderInventoryUpdate(OrderEvent orderEvent) {
        log.info("Processing inventory update for order: {}", orderEvent.getOrderNumber());
        
        orderEvent.getOrderItems().forEach(item -> {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product != null) {
                int newStock = product.getStockQuantity() - item.getQuantity();
                product.setStockQuantity(Math.max(0, newStock));
                productRepository.save(product);
                
                log.info("Updated stock for product: {} - New quantity: {}", 
                        product.getName(), product.getStockQuantity());
                
                // Check if stock is low or depleted
                if (product.getStockQuantity() == 0) {
                    log.warn("Product {} is out of stock", product.getName());
                } else if (product.getStockQuantity() <= 5) {
                    log.warn("Product {} has low stock: {}", product.getName(), product.getStockQuantity());
                }
            }
        });
    }
    
    public void restoreInventoryForCancelledOrder(OrderEvent orderEvent) {
        log.info("Restoring inventory for cancelled order: {}", orderEvent.getOrderNumber());
        
        orderEvent.getOrderItems().forEach(item -> {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product != null) {
                int newStock = product.getStockQuantity() + item.getQuantity();
                product.setStockQuantity(newStock);
                productRepository.save(product);
                
                log.info("Restored stock for product: {} - New quantity: {}", 
                        product.getName(), product.getStockQuantity());
            }
        });
    }
    
    public void updateProductStock(InventoryEvent inventoryEvent) {
        log.info("Updating stock for product: {}", inventoryEvent.getProductId());
        
        Product product = productRepository.findById(inventoryEvent.getProductId()).orElse(null);
        if (product != null) {
            product.setStockQuantity(inventoryEvent.getNewStockLevel());
            productRepository.save(product);
            
            log.info("Stock updated for product: {} - New quantity: {}", 
                    product.getName(), product.getStockQuantity());
        }
    }
    
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts(5);
    }
    
    public List<Product> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }
} 