-- Test data for Spring Boot 2 Migration Test Project
-- This file is loaded using spring.datasource.data property (SB2 naming)

-- Insert test users
-- Note: Passwords are BCrypt encoded versions of: password123, admin123, testpass
INSERT INTO users (username, email, password, full_name, created_at) VALUES
    ('admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye2KIW3JFOPjSvhpDFVvYV/M.h5TWD/hi', 'Administrator', CURRENT_TIMESTAMP),
    ('user1', 'user1@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye2KIW3JFOPjSvhpDFVvYV/M.h5TWD/hi', 'Test User One', CURRENT_TIMESTAMP),
    ('user2', 'user2@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye2KIW3JFOPjSvhpDFVvYV/M.h5TWD/hi', 'Test User Two', CURRENT_TIMESTAMP);

-- Insert test orders
INSERT INTO orders (user_id, product_name, quantity, total_price, status, created_at) VALUES
    (1, 'Laptop', 1, 1299.99, 'COMPLETED', CURRENT_TIMESTAMP),
    (1, 'Mouse', 2, 49.98, 'PENDING', CURRENT_TIMESTAMP),
    (2, 'Keyboard', 1, 79.99, 'PENDING', CURRENT_TIMESTAMP),
    (2, 'Monitor', 1, 399.99, 'COMPLETED', CURRENT_TIMESTAMP),
    (3, 'Headphones', 1, 149.99, 'CANCELLED', CURRENT_TIMESTAMP),
    (3, 'Webcam', 2, 159.98, 'PENDING', CURRENT_TIMESTAMP);
