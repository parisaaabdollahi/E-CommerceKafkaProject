package org.microservice.kafkaproject.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.microservice.kafkaproject.model.Product;
import org.microservice.kafkaproject.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing sample data...");
        
        if (productRepository.count() == 0) {
            createSampleProducts();
            log.info("Sample products created successfully");
        } else {
            log.info("Database already contains data, skipping initialization");
        }
    }
    
    private void createSampleProducts() {
        Product laptop = new Product();
        laptop.setName("MacBook Pro 16\"");
        laptop.setDescription("Apple MacBook Pro with M2 Pro chip, 16GB RAM, 512GB SSD");
        laptop.setPrice(new BigDecimal("2499.99"));
        laptop.setStockQuantity(10);
        laptop.setCategory("Electronics");
        laptop.setActive(true);
        
        Product smartphone = new Product();
        smartphone.setName("iPhone 15 Pro");
        smartphone.setDescription("Apple iPhone 15 Pro with A17 Pro chip, 128GB storage");
        smartphone.setPrice(new BigDecimal("999.99"));
        smartphone.setStockQuantity(25);
        smartphone.setCategory("Electronics");
        smartphone.setActive(true);
        
        Product headphones = new Product();
        headphones.setName("Sony WH-1000XM5");
        headphones.setDescription("Wireless noise-canceling headphones with 30-hour battery life");
        headphones.setPrice(new BigDecimal("399.99"));
        headphones.setStockQuantity(15);
        headphones.setCategory("Electronics");
        headphones.setActive(true);
        
        Product book = new Product();
        book.setName("Clean Code");
        book.setDescription("A Handbook of Agile Software Craftsmanship by Robert C. Martin");
        book.setPrice(new BigDecimal("49.99"));
        book.setStockQuantity(50);
        book.setCategory("Books");
        book.setActive(true);
        
        Product coffee = new Product();
        coffee.setName("Starbucks Premium Coffee");
        coffee.setDescription("Premium Arabica coffee beans, medium roast, 1kg bag");
        coffee.setPrice(new BigDecimal("24.99"));
        coffee.setStockQuantity(100);
        coffee.setCategory("Food & Beverages");
        coffee.setActive(true);
        
        Product tshirt = new Product();
        tshirt.setName("Cotton T-Shirt");
        tshirt.setDescription("100% cotton t-shirt, available in multiple colors and sizes");
        tshirt.setPrice(new BigDecimal("19.99"));
        tshirt.setStockQuantity(75);
        tshirt.setCategory("Clothing");
        tshirt.setActive(true);
        
        productRepository.saveAll(Arrays.asList(laptop, smartphone, headphones, book, coffee, tshirt));
    }
} 