-- Manual SQL script to add image_url column to cars table
-- Run this if you're not using Flyway/Liquibase migrations
-- MySQL compatible version (doesn't support IF NOT EXISTS in ALTER TABLE)

-- Method 1: Simple approach (will error if column already exists, but that's okay)
-- Just run this - if column exists, you'll get an error which you can ignore
ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';

-- Method 2: Safe approach using stored procedure logic
-- Uncomment below if you want to check first before adding

/*
-- Check if column exists before adding (idempotent)
SET @dbname = DATABASE();
SET @tablename = 'cars';
SET @columnname = 'image_url';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (TABLE_SCHEMA = @dbname)
      AND (TABLE_NAME = @tablename)
      AND (COLUMN_NAME = @columnname)
  ) > 0,
  'SELECT 1 AS column_exists',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' TEXT NULL COMMENT ''Firebase Storage public URL for car image''')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;
*/

-- Verify the column was added
-- SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_COMMENT
-- FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_SCHEMA = DATABASE()
--   AND TABLE_NAME = 'cars' 
--   AND COLUMN_NAME = 'image_url';
