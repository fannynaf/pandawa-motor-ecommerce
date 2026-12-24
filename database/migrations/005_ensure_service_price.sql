-- Ensure the workshop service estimate column exists and supports DECIMAL(15,2).
-- Safe to run repeatedly on MySQL/MariaDB installations.
SET @has_service_price = (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'services'
    AND column_name = 'price'
);

SET @service_price_sql = IF(
  @has_service_price = 0,
  'ALTER TABLE services ADD COLUMN price DECIMAL(15,2) NULL AFTER description',
  'ALTER TABLE services MODIFY COLUMN price DECIMAL(15,2) NULL'
);

PREPARE ensure_service_price_stmt FROM @service_price_sql;
EXECUTE ensure_service_price_stmt;
DEALLOCATE PREPARE ensure_service_price_stmt;
