-- Pandawa Motor E-Commerce v10: bukti transfer dan biaya pemasangan.
-- Aman dijalankan ulang pada MySQL 8.x.

SET @migration_sql = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema=DATABASE() AND table_name='orders' AND column_name='installation_fee') = 0,
  'ALTER TABLE orders ADD COLUMN installation_fee DECIMAL(15,2) NOT NULL DEFAULT 0 AFTER installation_requested',
  'SELECT 1'
);
PREPARE migration_stmt FROM @migration_sql;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @migration_sql = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema=DATABASE() AND table_name='orders' AND column_name='payment_proof_path') = 0,
  'ALTER TABLE orders ADD COLUMN payment_proof_path VARCHAR(500) NULL AFTER payment_status',
  'SELECT 1'
);
PREPARE migration_stmt FROM @migration_sql;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

ALTER TABLE orders
  MODIFY payment_status ENUM('BELUM DIBAYAR','MENUNGGU VERIFIKASI','LUNAS') NOT NULL DEFAULT 'BELUM DIBAYAR';

CREATE TABLE IF NOT EXISTS app_settings (
  setting_key VARCHAR(80) PRIMARY KEY,
  setting_value VARCHAR(255) NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;
