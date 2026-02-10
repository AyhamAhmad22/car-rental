-- Simple MySQL script to add image_url column
-- This will work in MySQL 5.7+ and MariaDB
-- If column already exists, you'll get an error - just ignore it

USE car_rental_db;

-- Add image_url column
ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';

-- Verify it was added
DESCRIBE cars;
