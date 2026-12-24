# Catatan Revisi UI v7

## Perubahan
- Memperbesar font judul, deskripsi, kategori, daftar layanan, harga, status stok, tombol, navigasi, dan informasi kontak.
- Menata ulang teks manfaat di Beranda agar judul dan deskripsi dapat membungkus dengan benar pada lebar 1024 px.
- Memecah judul katalog pada kartu Beranda agar tidak terpotong.
- Memperbesar ruang vertikal pada kartu layanan dan katalog.
- Merapikan halaman Tentang Kami menjadi pengenalan, dua kartu kelompok layanan, dan galeri lima foto.
- Mengubah galeri menjadi mode contain agar foto terlihat utuh dan tidak terpotong.
- Menghapus bagian instansi/klien dari profil publik.
- Memakai foto spooring dari aset project untuk galeri, tanpa foto kendaraan belakang yang memperlihatkan plat nomor.

## Validasi
- 26 file Java berhasil dikompilasi dengan `javac --release 17`.
- Halaman Beranda, Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak berhasil dirender melalui GUI.
- Preview dibuat pada resolusi 1024 × 768.
- Beranda dan Tentang Kami juga diuji pada resolusi 1600 × 1000.
- Maven dan MySQL tidak tersedia di lingkungan pengujian ini, sehingga build Maven dan transaksi database perlu diuji secara lokal.
