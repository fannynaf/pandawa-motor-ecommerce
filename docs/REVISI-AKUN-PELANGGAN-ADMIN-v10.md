# Revisi Akun Pelanggan dan Admin v10

## Ruang lingkup

Revisi ini mempertahankan struktur visual dan fungsi lain dari source v9. Perubahan hanya menyentuh elemen yang ditandai pada 12 foto masukan.

## Perubahan antarmuka

1. Menghapus navigasi duplikat pada footer Beranda publik. Navigasi utama tetap berada di header.
2. Mengganti label tombol katalog menjadi **Lihat Semua Produk**.
3. Menata ulang dialog checkout dan merapikan alignment panel pembayaran.
4. Mengurangi ruang kosong pada kartu katalog pelanggan agar foto produk lebih dekat dengan Detail dan Keranjang.
5. Menjaga filter kategori sebagai dropdown dan membatasi jumlah baris popup agar pilihan kategori mudah dibaca.
6. Menampilkan daftar barang, harga satuan, subtotal, biaya pemasangan, dan total sebelum pelanggan mengonfirmasi pesanan.
7. Menyediakan unggah bukti transfer dari halaman Pesanan Saya dan tampilan bukti bagi admin.
8. Menambahkan biaya jasa pemasangan yang admin kelola dari halaman Layanan Bengkel. Sistem memasukkan biaya tersebut ke total checkout dan menyimpan nilai biaya pada pesanan.
9. Memindahkan tombol Tambah Produk ke kelompok tindakan di dekat Edit, Detail, dan Ubah Status.
10. Memindahkan tombol Tambah Layanan ke kelompok tindakan yang sama.
11. Memperbaiki input harga layanan agar menerima angka sampai 15 digit. Input menerima angka saja dan mengubah nilai ke format rupiah saat ditampilkan.

## Aturan pembayaran

- Checkout transfer membuat pembayaran berstatus `BELUM DIBAYAR`.
- Setelah pelanggan mengunggah foto bukti transfer, status menjadi `MENUNGGU VERIFIKASI`.
- Admin memeriksa bukti dan mutasi Bank BJB, kemudian mengubah status menjadi `LUNAS`.
- Pembayaran tunai tetap `BELUM DIBAYAR` sampai admin mengonfirmasi uang diterima.
- Sistem tidak menyatakan pembayaran lunas hanya karena pelanggan menyelesaikan checkout atau mengunggah gambar. Aplikasi belum terhubung dengan API perbankan atau payment gateway.

## Migrasi database

Aplikasi menjalankan `SchemaMigrator` saat koneksi database berhasil. Untuk instalasi lama, migrasi menambahkan `orders.installation_fee`, `orders.payment_proof_path`, nilai status `MENUNGGU VERIFIKASI`, dan tabel `app_settings`. Jika akun database tidak memiliki izin `ALTER TABLE`, jalankan migrasi SQL pada folder `database/migrations` menggunakan akun dengan hak akses yang sesuai.

## Validasi

- Seluruh file Java berhasil dikompilasi menggunakan `javac --release 17`.
- Maven tidak tersedia pada lingkungan ini, sehingga `mvn clean package` belum dijalankan.
- MySQL tidak tersedia pada lingkungan ini, sehingga migrasi dan alur transaksi belum dapat diuji terhadap database aktif.
