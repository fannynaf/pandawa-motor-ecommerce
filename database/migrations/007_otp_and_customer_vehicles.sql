-- Migration 007: OTP verification codes & Customer Vehicle Gallery (Galeri Mobil Pembeli)

CREATE TABLE IF NOT EXISTS otp_codes (
  otp_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(160) NOT NULL,
  phone VARCHAR(30) NULL,
  purpose ENUM('LOGIN','REGISTER') NOT NULL DEFAULT 'LOGIN',
  otp_code VARCHAR(10) NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  used_at TIMESTAMP NULL,
  attempts INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_otp_email_purpose (email, purpose, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer_vehicles (
  vehicle_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT UNSIGNED NOT NULL,
  vehicle_brand VARCHAR(80) NOT NULL,
  vehicle_model VARCHAR(100) NOT NULL,
  plate_number VARCHAR(20) NOT NULL,
  vehicle_year SMALLINT UNSIGNED NULL,
  vehicle_color VARCHAR(40) NULL,
  notes VARCHAR(255) NULL,
  photo_path VARCHAR(500) NULL,
  is_default TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_customer_vehicles_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
  CONSTRAINT uq_customer_vehicle_plate UNIQUE (customer_id, plate_number),
  INDEX idx_customer_vehicles_customer (customer_id)
) ENGINE=InnoDB;
