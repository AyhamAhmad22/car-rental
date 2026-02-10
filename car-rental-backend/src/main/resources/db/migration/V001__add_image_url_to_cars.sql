-- Migration: Add image_url column to cars table
-- This migration adds support for Firebase Storage image URLs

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
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' TEXT NULL')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- Add comment to column
ALTER TABLE cars MODIFY COLUMN image_url TEXT NULL COMMENT 'Firebase Storage public URL for car image';
