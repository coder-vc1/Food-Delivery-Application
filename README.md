# Food Delivery Order Processing Service

A scalable backend service for processing food delivery orders built with Java, Spring Boot, and MySQL.

## Features

- RESTful API for order management
- Asynchronous order processing with in-memory queue
- Comprehensive validation and error handling
- Pagination support for order retrieval
- Database optimization with proper indexing
- Background order status updates

## Tech Stack

- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA**
- **MySQL 8.0**
- **Maven**
- **Lombok**

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## Setup Instructions

### 1. Database Setup

```sql
CREATE DATABASE food_delivery;
USE food_delivery;

-- Tables will be auto-created by Hibernate
```

### 2. Clone and Build

```bash
git clone <repository-url>
cd food-delivery-service
mvn clean install
```

### 3. Configuration

Update `application.yml` with your database credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/food_delivery?useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password
```

### 4. Run Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Base URL: `http://localhost:8080/api/v1/orders`

### 1. Create Order
**POST** `/create-order`

```json
{
  "customerName": "John Doe",
  "totalAmount": 25.99,
  "items": [
    {
      "itemName": "Margherita Pizza",
      "quantity": 1,
      "price": 15.99
    },
    {
      "itemName": "Coca Cola",
      "quantity": 2,
      "price": 5.00
    }
  ]
}
```

**Response:**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "items": [...],
  "totalAmount": 25.99,
  "orderTime": "2025-09-17T10:30:00",
  "updatedTime": "2025-09-17T10:30:00",
  "orderStatus": "PENDING"
}
```

### 2. Get All Orders
**GET** `/get-all-orders?page=0&size=10&sortBy=orderTime&sortDir=desc`

### 3. Get Order by ID
**GET** `/{orderId}`

### 4. Update Order Status
**PUT** `/{orderId}/status`

```json
{
  "orderStatus": "PROCESSED"
}
```

### 5. Get Orders by Status
**GET** `/status/{status}?page=0&size=10`

### 6. Get Orders by Customer
**GET** `/customer/{customerName}?page=0&size=10`

## Order Status Flow

1. **PENDING** → Order created and queued for processing
2. **PROCESSING** → Order being processed by background service
3. **PROCESSED** → Order processing completed
4. **DELIVERED** → Order delivered to customer
5. **CANCELLED** → Order cancelled

## Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   REST API      │    │   Service Layer  │    │   Data Layer    │
│                 │    │                  │    │                 │
│ OrderController │───▶│ OrderService     │───▶│ OrderRepository │
│                 │    │ QueueService     │    │ MySQL Database  │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌──────────────────┐
                       │ Background Queue │
                       │ OrderConsumer    │
                       │ Service          │
                       └──────────────────┘
```

## Database Schema

### Orders Table
```sql
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    order_status VARCHAR(20) NOT NULL,
    INDEX idx_customer_name (customer_name),
    INDEX idx_order_status (order_status),
    INDEX idx_order_time (order_time)
);
```

### Order Items Table
```sql
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

## Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify
```

## Configuration Properties

| Property | Default | Description |
|----------|---------|-------------|
| `app.queue.enabled` | `true` | Enable/disable queue processing |
| `server.port` | `8080` | Application port |

## Error Handling

The API returns structured error responses:

```json
{
  "timestamp": "2025-09-17T10:30:00",
  "status": 404,
  "error": "Order Not Found",
  "message": "Order not found with ID: 123",
  "validationErrors": {}
}
```

## Monitoring

- Queue status logging every 30 seconds
- Comprehensive request/response logging
- Database query optimization with indexes

## Future Enhancements

- AWS SQS integration
- Redis caching layer
- Metrics and monitoring (Micrometer/Prometheus)
- API documentation with Swagger/OpenAPI
- Docker containerization
- Unit and integration test coverage
