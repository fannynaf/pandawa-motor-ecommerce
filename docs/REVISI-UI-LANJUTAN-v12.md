# Revisi UI dan Booking Servis v12

## Perubahan antarmuka

1. Katalog pelanggan memakai layout kartu yang membungkus dan memusatkan kartu per baris. Filter dengan satu atau beberapa hasil tidak lagi menyebarkan kartu ke sisi kiri dan kanan secara berlebihan.
2. Tombol Booking servis baru berada pada baris pencarian dan filter status, bukan berdiri sendiri di samping judul.
3. Toolbar Produk dan Layanan Bengkel admin menggabungkan pencarian, filter, tambah, edit, detail, dan ubah status ke satu area responsif. Toolbar akan membungkus ke baris berikutnya jika lebar jendela tidak mencukupi.
4. Halaman Stok Barang menggunakan heading, ringkasan, dan toolbar selebar area konten agar sejajar dengan halaman Kelola Produk.

## Tarif dan estimasi booking

1. Input nominal rupiah kini dapat diketik langsung. Tombol spinner tetap tersedia sebagai opsi tambahan.
2. Harga layanan Booking Servis dan biaya pemasangan sparepart diberi label yang berbeda untuk mencegah salah pengaturan.
3. Harga layanan tampil sebagai estimasi pada katalog layanan, formulir booking, riwayat booking pelanggan, dan detail booking admin.
4. Saat booking dibuat, aplikasi menyimpan snapshot estimasi biaya layanan. Perubahan tarif layanan di kemudian hari tidak mengubah estimasi pada booking yang sudah dibuat.
5. Jika admin belum menetapkan tarif layanan, aplikasi menampilkan keterangan bahwa estimasi belum tersedia dan bengkel akan mengonfirmasi biaya.

## Database

- Menambahkan kolom `service_bookings.estimated_price DECIMAL(15,2) NULL`.
- Migrasi otomatis menambahkan kolom pada database lama.
- Booking lama yang dibuat sebelum migrasi tidak memiliki snapshot estimasi. Aplikasi menandainya sebagai belum ditetapkan agar tidak menampilkan tarif baru seolah-olah merupakan harga yang disepakati saat booking.

## Pengujian

- Pengujian kompilasi Java dilakukan setelah perubahan.
- Uji interaksi langsung dengan MySQL tetap perlu dilakukan pada komputer yang menjalankan database operasional.
