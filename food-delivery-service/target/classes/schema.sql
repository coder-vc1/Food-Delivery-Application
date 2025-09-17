
-- Create database if not exists
CREATE DATABASE IF NOT EXISTS food_delivery;
USE food_delivery;

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    INDEX idx_customer_name (customer_name),
    INDEX idx_order_status (order_status),
    INDEX idx_order_time (order_time)
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id)
);

-- Insert sample data (optional)
INSERT INTO orders (customer_name, total_amount, order_status) VALUES
('John Doe', 25.99, 'PENDING'),
('Jane Smith', 18.50, 'PROCESSED'),
('Bob Johnson', 32.75, 'DELIVERED');

INSERT INTO order_items (order_id, item_name, quantity, price) VALUES
(1, 'Margherita Pizza', 1, 15.99),
(1, 'Coca Cola', 2, 2.50),
(1, 'Garlic Bread', 1, 4.99),
(2, 'Chicken Burger', 1, 12.99),
(2, 'French Fries', 1, 5.51),
(3, 'Pasta Carbonara', 1, 16.99),
(3, 'Caesar Salad', 1, 8.99),
(3, 'Tiramisu', 1, 6.77);