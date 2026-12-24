# Verifikasi UI Pandawa Motor v6

Tanggal: 11 Desember 2026

## Perubahan

- Hero Beranda memakai mobil putih asli yang diekstrak dari sampul PDF Company Profile Pandawa Motor. PDF menyediakan gambar kendaraan dan soft mask transparansi terpisah. Aplikasi menggabungkan keduanya menjadi PNG transparan.
- Ukuran hero, tombol, kartu keunggulan, panel layanan, dan panel katalog dibuat lebih ringkas.
- Ukuran teks deskripsi dan beberapa label dinaikkan agar tetap terbaca.
- Bagian Instansi & Perusahaan beserta strip logo dihapus dari halaman Tentang Kami.

## Pemeriksaan

- Seluruh 26 file Java berhasil dikompilasi dengan `javac --release 17`.
- UI Beranda diuji pada resolusi 1600 x 1000 dan 1024 x 768.
- Navigasi Beranda, Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak diuji melalui GUI Swing.
- Klik menu Kontak membuka halaman Kontak dan mengatur posisi scroll ke bagian atas.
- Profil perusahaan diuji dan tidak lagi menampilkan bagian Instansi & Perusahaan.
- Build Maven dan koneksi MySQL belum dijalankan karena Maven serta server database tidak tersedia di lingkungan verifikasi.
