-- ============================================================
-- Inventory Management System - Database Setup Script
-- ============================================================
-- Run this script in MySQL Workbench, or via command line:
--     mysql -u root -p < inventory_db.sql
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS inventory_db;

-- 2. Select the database to use
USE inventory_db;

-- 3. Create the products table
CREATE TABLE IF NOT EXISTS products (
    product_id     INT AUTO_INCREMENT PRIMARY KEY,
    product_name   VARCHAR(100)  NOT NULL,
    category       VARCHAR(50)   NOT NULL,
    quantity       INT           NOT NULL DEFAULT 0,
    price          DOUBLE        NOT NULL DEFAULT 0.0,
    supplier_name  VARCHAR(100)  NOT NULL
);

-- 4. (Optional) Insert a few sample rows so the app has data to show immediately
INSERT INTO products (product_name, category, quantity, price, supplier_name) VALUES
('HP Laptop 15s',      'Electronics', 25, 45999.00, 'HP India Pvt Ltd'),
('Logitech Mouse M235', 'Accessories', 8,    699.00, 'Logitech Distributors'),
('Office Chair Deluxe', 'Furniture',   15,  5499.00, 'Comfort Furnitures'),
('A4 Paper Ream',       'Stationery',  5,    250.00, 'Paper World'),
('Samsung Monitor 24in','Electronics', 12, 11999.00, 'Samsung Electronics');

-- 5. Verify the data
SELECT * FROM products;
