-- Jalankan hanya pada database lama yang sudah memiliki tabel orders,
-- apabila aplikasi belum sempat menjalankan migrasi otomatis.
ALTER TABLE orders
  ADD COLUMN installation_requested TINYINT(1) NOT NULL DEFAULT 0 AFTER payment_method;
