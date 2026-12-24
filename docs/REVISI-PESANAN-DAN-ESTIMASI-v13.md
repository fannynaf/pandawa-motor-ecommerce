# Revisi Pesanan dan Estimasi Layanan v13

## Tata letak pesanan

- Kartu ringkasan pada halaman Riwayat Pesanan pelanggan dan Manajemen Pesanan admin kini memakai lebar area konten secara penuh dan tersusun dalam tiga kolom seimbang.
- Kolom pencarian, filter status, serta tombol tindakan berada dalam satu toolbar responsif yang rata kiri. Toolbar membungkus ke baris berikutnya jika lebar jendela tidak mencukupi.
- Fungsi unggah bukti, lihat bukti, dan pembaruan status tidak diubah.

## Pemisahan tarif layanan dan biaya pemasangan

- Tombol pengaturan biaya tambahan checkout diberi label **Tarif pasang sparepart**. Dialog menjelaskan bahwa tarif tersebut hanya berlaku saat pelanggan membeli sparepart sekaligus meminta pemasangan.
- Tombol edit layanan diberi label **Edit estimasi**. Admin harus memilih baris layanan terlebih dahulu, kemudian mengatur tarif jasa seperti Balancing, Spooring, atau Tune Up melalui dialog tersebut.
- Form edit layanan menjelaskan bahwa harga jasa akan tampil pada katalog pelanggan dan formulir Booking Servis. Harga jasa tidak sama dengan biaya pasang sparepart.
- Setelah penyimpanan, aplikasi membaca kembali harga dari database dan membandingkannya dengan nilai yang dimasukkan. Aplikasi hanya menampilkan konfirmasi berhasil setelah nilai database cocok.
- Jika verifikasi database gagal, aplikasi menampilkan pesan kesalahan dan membatalkan transaksi database.
- Setelah penyimpanan berhasil, halaman layanan memuat ulang data dari database.

## Database dan booking

- Migrasi kompatibilitas menambahkan `services.price DECIMAL(15,2) NULL` jika kolom tersebut belum tersedia. Jika kolom sudah tersedia tetapi tipenya belum sesuai, migrasi memperbarui tipenya.
- Booking baru menyimpan snapshot estimasi harga jasa saat pelanggan membuat booking. Perubahan tarif layanan berikutnya tidak mengubah booking yang sudah dibuat.
- Biaya pemasangan sparepart tetap tersimpan pada pengaturan tersendiri dan tidak mengubah harga jasa layanan.

## Batas pengujian

- Seluruh source Java dikompilasi dengan `javac --release 17`.
- Tampilan halaman Riwayat Pesanan pelanggan, Manajemen Pesanan admin, dan Layanan Bengkel admin diuji dengan data simulasi pada Swing GUI.
- Pengujian simpan dan baca harga melalui MySQL operasional tetap perlu dilakukan pada komputer pengguna karena lingkungan validasi ini tidak menyediakan server MySQL.
