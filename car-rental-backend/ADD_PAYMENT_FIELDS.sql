-- Add payment method-specific fields to payments table
-- Run this script to update the database schema

ALTER TABLE payments 
ADD COLUMN IF NOT EXISTS card_holder_name VARCHAR(100) NULL COMMENT 'Card holder name for card payments',
ADD COLUMN IF NOT EXISTS card_number VARCHAR(20) NULL COMMENT 'Masked card number (last 4 digits only)',
ADD COLUMN IF NOT EXISTS expiry_date VARCHAR(10) NULL COMMENT 'Card expiry date (MM/YY format)',
ADD COLUMN IF NOT EXISTS wallet_phone_number VARCHAR(20) NULL COMMENT 'Phone number for wallet payments',
ADD COLUMN IF NOT EXISTS wallet_id VARCHAR(50) NULL COMMENT 'Wallet ID for wallet payments';

-- Note: These fields are optional and only populated based on payment method:
-- - Card payments: card_holder_name, card_number, expiry_date
-- - Wallet payments: wallet_phone_number, wallet_id
-- - Cash payments: No additional fields
