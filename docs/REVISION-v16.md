# v16 — revisi
- Notifikasi penjual setiap 5 detik; menghitung pesanan menunggu konfirmasi/verifikasi dan booking menunggu konfirmasi.
- Kalender dan slot 30 menit, validasi WIB. Jadwal awal asumsi Senin–Sabtu 08:00–17:00, ubah lewat Profil Bengkel.
- Jam berjalan di header. Jadwal pada header dimuat saat login atau setelah edit lokal.
- Tarif per produk/unit, pilihan jumlah pemasangan, snapshot di order_items, rincian pesanan. Tarif awal simulasi, ubah melalui Layanan Bengkel > Tarif pasang sparepart.
- Warna status solid, pilihan status berurutan, pembayaran ditolak, stok kembali saat pembatalan sesuai mekanisme lama. Istilah status lama dipertahankan untuk kompatibilitas; belum ada status khusus siap dipasang, invoice cetak, atau alur refund. Alasan pesanan disimpan di app_settings; alasan booking belum ditambahkan.
- Migrasi otomatis saat startup. Backup database terlebih dahulu. Jangan impor ulang SQL utama ke database aktif. Riwayat lama mempertahankan total pemasangan, tanpa rincian unit yang memang tidak tersedia.
- Kompilasi javac --release 17 berhasil; belum diuji dengan MySQL, Maven atau GUI.
