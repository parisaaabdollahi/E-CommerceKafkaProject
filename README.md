# Kafka E-commerce Project

A simple e-commerce system built with Spring Boot, Java, and Apache Kafka to demonstrate fundamental Kafka concepts including producers, consumers, and event-driven architecture.

## 🚀 Features

- **Product Management**: CRUD operations for products with inventory tracking
- **Order Processing**: Create, confirm, and cancel orders with real-time inventory updates
- **Kafka Integration**: Event-driven architecture using Kafka as message broker
- **Real-time Notifications**: Automated notifications for order status changes and inventory alerts
- **H2 Database**: In-memory database for development and testing
- **Docker Support**: Easy setup with Docker Compose for Kafka infrastructure

## 🏗️ Architecture

### Kafka Topics
- **orders-topic**: Handles order-related events (created, confirmed, cancelled)
- **inventory-topic**: Manages inventory updates and stock alerts
- **notifications-topic**: Sends customer and admin notifications

### Core Components
- **KafkaProducerService**: Publishes events to Kafka topics
- **KafkaConsumerService**: Consumes and processes events from Kafka topics
- **OrderService**: Business logic for order management
- **InventoryService**: Handles inventory operations and stock updates
- **NotificationService**: Manages customer and admin notifications

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.5.4, Java 17
- **Database**: H2 (in-memory)
- **Message Broker**: Apache Kafka
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose
- **Lombok**: Reduces boilerplate code

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker and Docker Compose

## 🚀 Quick Start

### 1. Start Kafka Infrastructure

```bash
# Start Kafka, Zookeeper, and Kafka UI
docker-compose up -d

# Verify services are running
docker-compose ps
```

### 2. Build and Run the Application

```bash
# Build the project
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Access Services

- **Application**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
- **Kafka UI**: http://localhost:8081

## 📚 API Endpoints

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create new product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products/category/{category}` - Get products by category
- `GET /api/products/low-stock` - Get low stock products
- `GET /api/products/out-of-stock` - Get out of stock products

### Orders
- `POST /api/orders` - Create new order
- `GET /api/orders/{orderNumber}` - Get order by number
- `POST /api/orders/{orderNumber}/confirm` - Confirm order
- `POST /api/orders/{orderNumber}/cancel` - Cancel order
- `GET /api/orders/customer/{customerEmail}` - Get customer orders

## 🔄 Kafka Event Flow

### Order Creation Flow
1. Customer creates order via REST API
2. `OrderService` validates order and saves to database
3. `KafkaProducerService` sends `ORDER_CREATED` event to `orders-topic`
4. `KafkaConsumerService` consumes the event
5. `InventoryService` updates product stock levels
6. `NotificationService` sends order confirmation

### Inventory Management Flow
1. Stock levels change due to orders
2. `InventoryService` detects low stock or out of stock
3. `KafkaProducerService` sends inventory events to `inventory-topic`
4. `KafkaConsumerService` processes inventory events
5. Admin notifications are sent for stock alerts

## 🧪 Testing the System

### 1. Create a Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Product",
    "description": "A test product",
    "price": 99.99,
    "stockQuantity": 50,
    "category": "Test",
    "active": true
  }'
```

### 2. Create an Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerEmail": "customer@example.com",
    "orderItems": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

### 3. Monitor Kafka Events
- Open Kafka UI at http://localhost:8081
- Navigate to Topics and view message streams
- Check consumer groups and offsets

## 🔍 Monitoring and Debugging

### Application Logs
The application provides detailed logging for:
- Kafka producer/consumer operations
- Order processing steps
- Inventory updates
- Notification sending

### H2 Database Console
- URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

### Kafka UI
- Monitor topics, partitions, and consumer groups
- View message contents and offsets
- Debug event flow and message processing

## 🐳 Docker Commands

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f kafka
docker-compose logs -f zookeeper

# Stop all services
docker-compose down

# Remove volumes (clears all data)
docker-compose down -v
```

## 📁 Project Structure

```
src/main/java/org/microservice/kafkaproject/
├── config/           # Configuration classes
├── controller/       # REST API controllers
├── event/           # Kafka event models
├── model/           # JPA entities
├── repository/      # Data access layer
├── service/         # Business logic services
└── KafkaProjectApplication.java
```

## 🔧 Configuration

Key configuration properties in `application.properties`:
- Kafka broker settings
- Database configuration
- Topic names
- Consumer group settings

## 🚨 Troubleshooting

### Common Issues

1. **Kafka Connection Failed**
   - Ensure Docker containers are running: `docker-compose ps`
   - Check Kafka logs: `docker-compose logs kafka`

2. **Port Already in Use**
   - Stop existing services on ports 8080, 9092, 2181
   - Modify ports in `docker-compose.yml` if needed

3. **Database Connection Issues**
   - H2 console accessible at `/h2-console`
   - Check application logs for database errors

## 📖 Learning Resources

This project demonstrates:
- **Kafka Producer/Consumer Pattern**: How to send and receive messages
- **Event-Driven Architecture**: Decoupling services through events
- **Topic Management**: Creating and configuring Kafka topics
- **Message Serialization**: JSON serialization for complex objects
- **Consumer Groups**: Managing message consumption across instances
- **Error Handling**: Robust error handling in Kafka consumers

## 🤝 Contributing

Feel free to enhance this project by:
- Adding more business logic
- Implementing additional Kafka patterns
- Adding unit and integration tests
- Enhancing error handling and monitoring
- Adding authentication and security

## 📄 License

This project is for educational purposes to demonstrate Kafka integration with Spring Boot. 