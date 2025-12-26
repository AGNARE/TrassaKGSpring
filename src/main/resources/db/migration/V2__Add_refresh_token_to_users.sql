-- Add columns for refresh token to the users table
ALTER TABLE users
ADD COLUMN refresh_token TEXT,
ADD COLUMN refresh_token_expiry_date TIMESTAMP;
