-- Simpan estimasi tarif layanan saat pelanggan membuat booking.
-- Jalankan satu kali pada database lama jika aplikasi belum menjalankan migrasi otomatis.
ALTER TABLE service_bookings
  ADD COLUMN estimated_price DECIMAL(15,2) NULL AFTER service_id;

-- Untuk booking lama, kolom dapat tetap NULL. Aplikasi menampilkan tarif layanan terkini
-- sebagai fallback sampai booking lama dibuka kembali.
