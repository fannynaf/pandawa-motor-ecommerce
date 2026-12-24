-- Ensure workshop service prices support the same 15-digit range as product prices.
ALTER TABLE services MODIFY price DECIMAL(15,2) NULL;
