# Verifikasi Teknis v11

Tanggal: 12 Desember 2026

## Hasil

| Pemeriksaan | Status |
|---|---|
| Kompilasi seluruh source Java dengan target Java 17 | Berhasil |
| Tampilan toolbar Produk admin | Berhasil diuji |
| Tampilan toolbar Layanan Bengkel admin | Berhasil diuji |
| Foto hero akun pelanggan tanpa nomor pelat yang terbaca | Berhasil diuji |
| Filter katalog dengan satu hasil produk | Berhasil diuji |
| Tampilan harga layanan yang sudah ditentukan | Berhasil diuji dengan data simulasi |
| Tampilan layanan tanpa tarif | Berhasil diuji dengan data simulasi |
| Grafik laporan penjualan enam bulan | Berhasil diuji dengan data simulasi |
| Format angka spinner dan kenaikan Rp1.000 | Berhasil diuji |
| Maven package | Belum diuji, Maven tidak tersedia |
| Migrasi dan transaksi MySQL aktif | Belum diuji, MySQL tidak tersedia |

## Catatan

Screenshot GUI memakai data simulasi untuk memeriksa tata letak dan perilaku komponen. Data tersebut bukan data operasional Pandawa Motor. Untuk menguji penyimpanan tarif layanan secara penuh, jalankan aplikasi pada komputer yang memiliki Maven, MySQL, dan database `pandawa_motor_db`.
