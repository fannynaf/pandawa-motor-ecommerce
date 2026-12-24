# Revisi Antarmuka Admin dan Pelanggan v11

## Ruang lingkup

Versi 11 menindaklanjuti tujuh catatan visual dan fungsional pada screenshot. Revisi hanya menyentuh toolbar admin, gambar hero akun pelanggan, grid hasil filter katalog, pengaturan harga layanan, dan diagram laporan penjualan.

## Perubahan

1. **Toolbar Produk Admin.** Tombol Tambah Produk mendapat lebar yang cukup untuk menampilkan label secara utuh. Baris filter dan baris tindakan menggunakan perataan kiri dan lebar penuh agar posisi tombol konsisten.
2. **Toolbar Layanan Bengkel Admin.** Tombol Tambah Layanan dan Tarif Pemasangan memakai pola tata letak yang sama. Tombol tarif memiliki tooltip yang membedakan biaya pemasangan sparepart dari harga layanan bengkel.
3. **Foto Beranda Pelanggan.** Hero akun pelanggan memakai foto kendaraan putih pada aset `storefront-workshop.jpg`. Area pelat nomor pada gambar tidak menampilkan nomor kendaraan yang dapat mengidentifikasi pelanggan.
4. **Grid Belanja Sparepart.** Tata letak hasil pencarian dan filter kategori kini menghitung ulang jumlah kolom dan tinggi panel setiap kali hasil berubah. Kartu produk memakai lebar terukur sehingga filter yang menghasilkan sedikit produk tidak meninggalkan kotak kosong memanjang.
5. **Input Tarif Pemasangan dan Harga Layanan.** Nominal tidak lagi mengandalkan input teks bebas. Komponen spinner memakai tombol naik/turun dengan kenaikan Rp1.000, format ribuan, dan batas maksimal 15 digit. Nilai 0 berarti gratis untuk tarif pemasangan.
6. **Pemisahan Harga Layanan dan Tarif Pemasangan.** Harga per layanan diatur pada form Tambah/Edit Layanan. Jika belum ditetapkan, admin memilih opsi `Konfirmasi di bengkel`. Tarif pemasangan merupakan biaya tambahan untuk opsi checkout ambil sekaligus pasang. Teks katalog pelanggan kini menampilkan harga layanan aktual, bukan label `Harga contoh`.
7. **Diagram Laporan Penjualan.** Grafik enam bulan terakhir memakai skala rupiah yang lebih proporsional, ruang label yang lebih lega, label nilai hanya untuk bulan dengan pendapatan, dan pesan kosong yang jelas jika belum ada transaksi lunas.

## Penyimpanan harga layanan

`ServiceDao` sudah menyimpan nilai harga layanan melalui kolom `services.price`. Versi 11 mempertahankan alur tersebut dan menambahkan migrasi agar kolom harga menggunakan `DECIMAL(15,2)` pada database lama. Setelah admin menyimpan harga pada form Edit Layanan, halaman admin memuat ulang data layanan dari database. Katalog pelanggan menampilkan nilai tersebut saat halaman dibuka kembali.

**Penting:** tombol Tarif Pemasangan tidak mengubah harga layanan seperti Spooring, Balancing, atau Tune-up. Tombol tersebut hanya mengatur biaya tambahan pemasangan sparepart saat checkout. Admin perlu mengisi harga masing-masing layanan melalui tombol Edit jika ingin menampilkan tarif layanan di katalog.

## Migrasi database

Aplikasi menjalankan migrasi `SchemaMigrator` saat koneksi database berhasil. Jika akun MySQL tidak memiliki izin `ALTER TABLE`, jalankan file `database/migrations/003_expand_service_price.sql` dengan akun yang memiliki izin tersebut.

## Validasi

- Seluruh source Java berhasil dikompilasi dengan `javac --release 17`.
- Uji tampilan GUI menggunakan data simulasi berhasil membuka halaman Beranda pelanggan, katalog dengan satu hasil filter, halaman Produk admin, halaman Layanan Bengkel admin, dan Dashboard admin.
- Uji komponen spinner memastikan nilai tampil dengan pemisah ribuan dan tombol panah menaikkan nominal sesuai langkah Rp1.000.
- Maven dan MySQL tidak tersedia pada lingkungan pengerjaan. Karena itu, `mvn clean package`, migrasi database aktif, dan uji simpan harga layanan ke MySQL lokal masih perlu dijalankan pada komputer Prof.
- Arsip ZIP akan diperiksa integritasnya setelah proses pengemasan.
