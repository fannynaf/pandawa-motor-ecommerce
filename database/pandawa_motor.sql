-- PANDAWA MOTOR E-COMMERCE
-- Database MySQL 8.x. Harga dan stok awal produk merupakan data simulasi dari prototype.
CREATE DATABASE IF NOT EXISTS pandawa_motor_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pandawa_motor_db;

CREATE TABLE IF NOT EXISTS users (
  user_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  phone VARCHAR(30) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customers (
  customer_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL UNIQUE,
  address VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS product_categories (
  category_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(100) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
  product_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  product_code VARCHAR(40) NOT NULL UNIQUE,
  product_name VARCHAR(160) NOT NULL,
  category_id BIGINT UNSIGNED NOT NULL,
  description TEXT NULL,
  price DECIMAL(15,2) NOT NULL DEFAULT 0,
  stock INT NOT NULL DEFAULT 0,
  image_path VARCHAR(500) NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES product_categories(category_id),
  CONSTRAINT chk_products_price CHECK (price >= 0),
  CONSTRAINT chk_products_stock CHECK (stock >= 0),
  INDEX idx_products_name (product_name),
  INDEX idx_products_category (category_id),
  INDEX idx_products_stock (stock)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS services (
  service_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  service_name VARCHAR(160) NOT NULL UNIQUE,
  description TEXT NULL,
  price DECIMAL(15,2) NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_services_price CHECK (price IS NULL OR price >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS carts (
  cart_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT UNSIGNED NOT NULL,
  status ENUM('ACTIVE','CHECKED_OUT') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_carts_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
  INDEX idx_carts_customer_status (customer_id,status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cart_items (
  cart_item_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  cart_id BIGINT UNSIGNED NOT NULL,
  product_id BIGINT UNSIGNED NOT NULL,
  quantity INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id) REFERENCES carts(cart_id) ON DELETE CASCADE,
  CONSTRAINT fk_cart_items_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT uq_cart_product UNIQUE (cart_id,product_id),
  CONSTRAINT chk_cart_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
  order_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_code VARCHAR(50) NOT NULL UNIQUE,
  customer_id BIGINT UNSIGNED NOT NULL,
  order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total_amount DECIMAL(15,2) NOT NULL,
  order_status ENUM('MENUNGGU KONFIRMASI','DIKONFIRMASI','SIAP DIAMBIL','SELESAI','DIBATALKAN') NOT NULL DEFAULT 'MENUNGGU KONFIRMASI',
  payment_method VARCHAR(50) NOT NULL DEFAULT 'TUNAI DI BENGKEL',
  installation_requested TINYINT(1) NOT NULL DEFAULT 0,
  installation_fee DECIMAL(15,2) NOT NULL DEFAULT 0,
  payment_status ENUM('BELUM DIBAYAR','MENUNGGU VERIFIKASI','LUNAS','DITOLAK') NOT NULL DEFAULT 'BELUM DIBAYAR',
  payment_proof_path VARCHAR(500) NULL,
  CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT chk_orders_total CHECK (total_amount >= 0),
  INDEX idx_orders_customer_date (customer_id,order_date),
  INDEX idx_orders_status (order_status,payment_status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS app_settings (
  setting_key VARCHAR(80) PRIMARY KEY,
  setting_value VARCHAR(255) NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT IGNORE INTO app_settings(setting_key,setting_value)
VALUES ('installation_fee','150000');

CREATE TABLE IF NOT EXISTS order_items (
  order_item_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  product_id BIGINT UNSIGNED NOT NULL,
  product_code VARCHAR(40) NOT NULL,
  product_name VARCHAR(160) NOT NULL,
  unit_price DECIMAL(15,2) NOT NULL,
  quantity INT NOT NULL,
  subtotal DECIMAL(15,2) NOT NULL,
  installed_quantity INT NOT NULL DEFAULT 0,
  installation_unit_fee DECIMAL(15,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_order_items_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS service_bookings (
  booking_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  booking_code VARCHAR(50) NOT NULL UNIQUE,
  customer_id BIGINT UNSIGNED NOT NULL,
  service_id BIGINT UNSIGNED NOT NULL,
  estimated_price DECIMAL(15,2) NULL,
  vehicle_brand VARCHAR(80) NOT NULL,
  vehicle_model VARCHAR(100) NOT NULL,
  plate_number VARCHAR(20) NOT NULL,
  booking_date DATE NOT NULL,
  booking_time TIME NOT NULL,
  complaint TEXT NULL,
  status ENUM('MENUNGGU KONFIRMASI','DIKONFIRMASI','SEDANG DIKERJAKAN','SELESAI','DIBATALKAN') NOT NULL DEFAULT 'MENUNGGU KONFIRMASI',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_bookings_service FOREIGN KEY (service_id) REFERENCES services(service_id),
  INDEX idx_bookings_date (booking_date,booking_time),
  INDEX idx_bookings_customer (customer_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS stock_movements (
  movement_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT UNSIGNED NOT NULL,
  movement_type ENUM('INITIAL','ADJUSTMENT_IN','ADJUSTMENT_OUT','ORDER_OUT','ORDER_CANCEL_IN') NOT NULL,
  quantity INT NOT NULL,
  reference_code VARCHAR(60) NULL,
  notes VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  INDEX idx_stock_product_date (product_id,created_at)
) ENGINE=InnoDB;

INSERT INTO product_categories(category_name) VALUES
('Oli & Pelumas'),('Sistem Pengereman'),('Pengapian'),('Filter'),('Kaki-kaki'),('Kelistrikan'),('Suspensi')
ON DUPLICATE KEY UPDATE category_name=VALUES(category_name);

INSERT INTO products(product_code,product_name,category_id,description,price,stock,image_path,is_active)
SELECT v.code,v.name,c.category_id,v.description,v.price,v.stock,v.image_path,1
FROM (
  SELECT 'PRD001' code,'Oli Mesin 1L' name,'Oli & Pelumas' category,'Oli mesin 1 liter. Data produk simulasi untuk pengembangan aplikasi.' description,55000.00 price,24 stock,NULL image_path UNION ALL
  SELECT 'PRD002','Kampas Rem','Sistem Pengereman','Kampas rem kendaraan. Data produk simulasi.',90000.00,15,NULL UNION ALL
  SELECT 'PRD003','Busi Standard','Pengapian','Busi kendaraan. Data produk simulasi.',25000.00,32,NULL UNION ALL
  SELECT 'PRD004','Filter Oli','Filter','Filter oli kendaraan. Data produk simulasi.',45000.00,18,NULL UNION ALL
  SELECT 'PRD005','Filter Bensin','Filter','Filter bahan bakar. Data produk simulasi.',65000.00,12,NULL UNION ALL
  SELECT 'PRD006','Ball Joint','Kaki-kaki','Komponen ball joint. Data produk simulasi.',135000.00,8,NULL UNION ALL
  SELECT 'PRD007','Tie Rod','Kaki-kaki','Komponen tie rod. Data produk simulasi.',110000.00,10,NULL UNION ALL
  SELECT 'PRD008','Accu Mobil','Kelistrikan','Aki kendaraan. Data produk simulasi.',850000.00,6,NULL UNION ALL
  SELECT 'PRD009','Shock Absorber','Suspensi','Komponen suspensi kendaraan. Data produk simulasi.',475000.00,5,NULL UNION ALL
  SELECT 'PRD010','Oli Transmisi','Oli & Pelumas','Oli transmisi kendaraan. Data produk simulasi.',95000.00,20,NULL
) v JOIN product_categories c ON c.category_name=v.category
ON DUPLICATE KEY UPDATE product_name=VALUES(product_name),category_id=VALUES(category_id),description=VALUES(description),price=VALUES(price),image_path=VALUES(image_path);

INSERT INTO stock_movements(product_id,movement_type,quantity,reference_code,notes)
SELECT p.product_id,'INITIAL',p.stock,p.product_code,'Stok awal dari data dummy' FROM products p
WHERE p.stock>0 AND NOT EXISTS (
  SELECT 1 FROM stock_movements sm WHERE sm.product_id=p.product_id AND sm.movement_type='INITIAL'
);

INSERT INTO services(service_name,description,price,is_active) VALUES
('Spooring','Penyelarasan sudut roda kendaraan.',NULL,1),
('Balancing','Penyeimbangan roda kendaraan.',NULL,1),
('Tune-up','Pemeriksaan dan perawatan komponen mesin kendaraan.',NULL,1),
('Ganti Oli','Penggantian oli mesin sesuai kebutuhan kendaraan.',NULL,1),
('Nitrogen','Pengisian nitrogen untuk ban kendaraan.',NULL,1),
('Uji Emisi','Pemeriksaan emisi gas buang kendaraan.',NULL,1),
('Service Injector','Pembersihan dan perawatan sistem injeksi.',NULL,1),
('Flushing Oli Matic','Perawatan fluida transmisi otomatis.',NULL,1),
('Flushing Power Steering','Perawatan fluida power steering.',NULL,1),
('Flushing Minyak Rem','Perawatan dan penggantian minyak rem.',NULL,1),
('Overhaul Engine','Pemeriksaan dan perbaikan komponen mesin secara menyeluruh.',NULL,1),
('Service Rack Steer','Pemeriksaan dan perbaikan sistem kemudi.',NULL,1),
('Service AC','Pemeriksaan dan perawatan sistem pendingin kabin.',NULL,1),
('Service Electrical','Pemeriksaan sistem kelistrikan kendaraan.',NULL,1)
ON DUPLICATE KEY UPDATE description=VALUES(description),is_active=VALUES(is_active);

-- Akun admin awal dibuat otomatis oleh aplikasi saat koneksi database pertama berhasil.
-- Email: admin@pandawamotor.local | Password awal: Admin@123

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
