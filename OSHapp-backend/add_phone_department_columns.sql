-- Add missing columns to users table
ALTER TABLE users ADD COLUMN phone_number VARCHAR(255);
ALTER TABLE users ADD COLUMN department VARCHAR(255); 