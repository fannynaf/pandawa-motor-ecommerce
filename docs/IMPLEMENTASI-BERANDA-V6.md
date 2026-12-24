# Implementasi Beranda v6

## Arah visual

Beranda memakai hero dua kolom dengan teks dan tindakan di kiri, serta mobil putih di kanan. Mobil berasal dari sampul PDF Company Profile Pandawa Motor. File PDF menyediakan gambar mobil dan soft mask transparansi sebagai dua aset terpisah. Proses ekstraksi mempertahankan gambar kendaraan asli dan menghasilkan PNG transparan. Aplikasi tidak menggunakan gambar mobil hasil AI.

## Perbaikan proporsi

- Tinggi hero dipadatkan menjadi 258 px.
- Tombol hero menggunakan ukuran tetap dan tidak lagi melebar memenuhi seluruh kolom.
- Kartu keunggulan dipadatkan menjadi 72 px.
- Jarak antarkomponen dan padding panel layanan/katalog dikurangi.
- Ukuran teks deskripsi, label, dan navigasi disesuaikan agar tetap terbaca.
- Header mempertahankan teks merek secara utuh pada resolusi 1024 x 768.

## Profil perusahaan

Halaman Tentang Kami menampilkan pengenalan perusahaan, ringkasan layanan, dan galeri kegiatan. Bagian Instansi & Perusahaan dan aset strip logo dihapus seluruhnya. Bagian legalitas juga tetap tidak ditampilkan pada profil publik.

## Navigasi

Menu Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak tetap membuka halaman tersendiri. Perpindahan halaman mengembalikan posisi scroll ke bagian atas halaman tujuan.

## Preview

- `previews/beranda-publik-v6.png`
- `previews/beranda-publik-1024-v6.png`
- `previews/profil-perusahaan-1024-v6.png`
