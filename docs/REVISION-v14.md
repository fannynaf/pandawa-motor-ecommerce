# Catatan Revisi v14

## Perbaikan

1. Tarif pemasangan standar sparepart memiliki nilai awal Rp150.000. Migrasi memakai `INSERT IGNORE`, sehingga nilai yang sudah ditentukan admin tidak ditimpa.
2. Pilihan checkout "Ambil sekaligus pasang di bengkel" selalu aktif setelah pengaturan awal tersedia. Total checkout memasukkan tarif pemasangan hanya ketika pelanggan memilih opsi pemasangan.
3. Tarif pemasangan sparepart tetap terpisah dari estimasi jasa layanan bengkel.
4. Halaman Stok Barang memiliki tombol **Perbarui stok**. Admin memilih produk, memasukkan jumlah stok akhir, dan dapat menambahkan catatan. DAO memperbarui stok dalam transaksi dan mencatat perubahan sebagai `ADJUSTMENT_IN` atau `ADJUSTMENT_OUT`.
5. Grafik laporan penjualan dapat diklik per bulan. Aplikasi membuka daftar transaksi dengan status pembayaran `LUNAS` untuk bulan tersebut, sesuai definisi pendapatan pada grafik.
6. Tabel menggunakan tipografi isi yang konsisten, tinggi baris lebih lega, zebra striping, dan tooltip yang menampilkan teks sel lengkap ketika pointer diarahkan ke sel.

## Database

- Migrasi baru: `database/migrations/006_default_installation_fee.sql`.
- Tarif awal hanya masuk jika `installation_fee` belum ada.
- Nilai tarif yang telah disimpan admin tetap dipertahankan.
- Riwayat penyesuaian stok menggunakan tabel `stock_movements` yang sudah tersedia.

## Verifikasi

- Seluruh 27 file Java berhasil dikompilasi dengan `javac --release 17`.
- Pengujian integrasi transaksi MySQL belum dijalankan pada lingkungan build ini. Jalankan aplikasi pada database lokal dan uji checkout, penyesuaian stok, serta klik grafik sebelum penggunaan operasional.
