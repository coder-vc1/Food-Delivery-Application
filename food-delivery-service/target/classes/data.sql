-- Insert sample data into orders
INSERT INTO orders (customer_name, total_amount, order_status) VALUES
('John Doe', 25.99, 'PENDING'),
('Jane Smith', 18.50, 'PROCESSED'),
('Bob Johnson', 32.75, 'DELIVERED');

-- Insert sample data into order_items
INSERT INTO order_items (order_id, item_name, quantity, price) VALUES
(1, 'Margherita Pizza', 1, 15.99),
(1, 'Coca Cola', 2, 2.50),
(1, 'Garlic Bread', 1, 4.99),
(2, 'Chicken Burger', 1, 12.99),
(2, 'French Fries', 1, 5.51),
(3, 'Pasta Carbonara', 1, 16.99),
(3, 'Caesar Salad', 1, 8.99),
(3, 'Tiramisu', 1, 6.77);

