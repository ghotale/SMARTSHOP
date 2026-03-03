CREATE DATABASE SmartShopDB;
USE SmartShopDB;

-- 1. Users Table
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    role ENUM('user', 'admin') DEFAULT 'user'
);

-- 2. Products Table
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL
);

-- 3. Purchases Table
CREATE TABLE purchases (
    purchase_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    product_id INT,
    quantity INT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Add products

-- Insert sample data into the products table
-- Fields: product_name, description, price, quantity
INSERT INTO products (product_name, description, price, quantity) VALUES 
('Laptop', 'High-performance 15-inch laptop with 16GB RAM', 75000.00, 10),
('Smartphone', 'Latest model 5G smartphone with 128GB storage', 45000.00, 25),
('Wireless Mouse', 'Ergonomic 2.4GHz wireless optical mouse', 1200.00, 50),
('Mechanical Keyboard', 'RGB backlit mechanical keyboard with blue switches', 3500.00, 15),
('Bluetooth Speaker', 'Portable waterproof speaker with 12-hour battery life', 2500.00, 30),
('External Hard Drive', '1TB USB 3.0 portable external hard drive', 4200.00, 20),
('Gaming Headset', 'Over-ear headset with noise-canceling microphone', 5500.00, 12),
('USB-C Hub', '7-in-1 adapter with HDMI, USB 3.0, and SD slots', 1800.00, 40),
('Power Bank', '20000mAh fast-charging portable power bank', 2200.00, 22),
('Smart Watch', 'Fitness tracker with heart rate monitor and GPS', 8500.00, 18);

---------------

select * from products;
select * from users;
select * from purchases;
SELECT * FROM products ORDER BY product_name ASC;

ALTER TABLE purchases 
ADD COLUMN total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00;

DELETE from users where user_id = '1';
commit;


