## Revisi Beranda publik v5

- Mengganti hero beranda dengan komposisi dua kolom, judul Pandawa Motor, deskripsi singkat, tombol Booking Servis dan Belanja Sparepart.
- Menggunakan foto dokumentasi bengkel asli pada area spooring. Foto di-crop agar nomor polisi tidak tampil.
- Menata empat keunggulan dalam satu baris: Sparepart Lengkap, Teknisi Berpengalaman, Layanan Berkualitas, dan Jadwal Fleksibel.
- Mengganti area bawah beranda menjadi ringkasan layanan bengkel dan pintasan katalog sparepart.
- Mengeluarkan panel kontak dan lokasi dari Beranda. Informasi tersebut hanya tampil pada halaman Kontak.
- Menyederhanakan footer menjadi identitas merek dan navigasi agar tidak mengulang nomor telepon maupun alamat di setiap halaman.
- Mempertahankan halaman Sparepart, Layanan Bengkel, Tentang Kami, Kontak, alur login, transaksi, booking, dan pengelolaan admin yang sudah tersedia.

## Verifikasi revisi v5

- Seluruh source Java berhasil dikompilasi menggunakan `javac --release 17`.
- GUI diuji pada resolusi 1024 × 768.
- Menu Kontak diuji melalui klik navigasi. Halaman Kontak terbuka pada posisi scroll 0.
- Halaman Beranda, Kontak, dan Tentang Kami berhasil dibuka melalui GUI.
- Maven dan server MySQL tidak tersedia di lingkungan build ini. Build Maven final dan transaksi dengan MySQL lokal masih perlu diuji pada komputer pengguna.

# Pembaruan Antarmuka Pandawa Motor E-Commerce

## Cakupan pembaruan

- **Layanan Bengkel Admin:** menambah ringkasan total, aktif, dan nonaktif; pencarian nama dan deskripsi; filter status; deskripsi multi-baris; indikator status; tombol detail; serta konfirmasi perubahan status.
- **Form Layanan:** memperbesar area deskripsi agar teks panjang lebih mudah dibaca dan diedit.
- **Produk Admin:** menambah ringkasan produk aktif, stok rendah, dan nonaktif; pencarian beberapa atribut; filter kategori dan status; detail produk; serta konfirmasi perubahan status.
- **Katalog Pelanggan:** menambah pencarian langsung, filter kategori, jumlah hasil, reset filter, dan detail produk dengan area deskripsi yang dapat digulir.
- **Dashboard Pelanggan:** menampilkan ringkasan keranjang, pesanan, booking, dan aktivitas terakhir.
- **Pesanan:** menambah ringkasan transaksi, pencarian, filter status, dan indikator visual status pesanan serta pembayaran.
- **Booking Servis:** menambah ringkasan booking, pencarian, filter status, detail keluhan, dan indikator status.
- **Monitoring Stok:** menambah ringkasan produk aktif, stok rendah, stok habis, pencarian, filter stok rendah, dan indikator kondisi stok.

## Batas verifikasi

Source Java berhasil dikompilasi dengan target Java 17. Build Maven, koneksi MySQL, dan uji alur GUI lengkap belum dijalankan pada lingkungan ini. Pengujian operasional tetap perlu dilakukan setelah konfigurasi database lokal tersedia.

## Catatan kompatibilitas

Pembaruan UI sebelumnya mempertahankan Java Swing, struktur DAO, model data, skema database, dan aturan transaksi. Pembaruan storefront terbaru menambahkan satu kolom transaksi melalui migrasi kompatibilitas.


## Pembaruan alur storefront dan transaksi

- Aplikasi kini membuka beranda publik sebelum login. Pengunjung dapat melihat katalog, profil perusahaan, layanan, alamat bengkel, nomor telepon, email, Instagram, serta tautan lokasi dan Instagram.
- Login dipisahkan menjadi Pembeli dan Penjual/Admin. Registrasi hanya tersedia untuk pembeli.
- Checkout menyediakan pilihan ambil sparepart saja atau ambil sekaligus pasang di bengkel. Biaya pemasangan belum ditetapkan dan harus dikonfirmasi admin.
- Checkout menyediakan pilihan transfer Bank BJB atau tunai di bengkel. Transfer menggunakan rekening 0014233911001 atas nama CV Pandawa Motor sesuai Company Profile. Bukti transfer dikirim pelanggan melalui WhatsApp dan diverifikasi manual oleh admin.
- Riwayat pesanan dan tabel admin menampilkan metode pembayaran serta pilihan pemasangan.
- Data alamat pelanggan tidak digunakan untuk checkout karena perusahaan tidak menyediakan pengiriman.
- Informasi publik diselaraskan dengan Company Profile: tanggal berdiri, pendiri, alamat, telepon, email, Instagram, dan daftar layanan.
- Menambahkan migrasi kolom `installation_requested` untuk database lama.

## Redesain visual storefront Pandawa Motor

- Mengganti beranda publik dengan storefront e-commerce otomotif yang lebih modern, memakai warna navy, biru, cyan, dan latar terang.
- Menata ulang header, navigasi, login pembeli/admin, hero banner, pencarian katalog, filter kategori, kartu produk, panel informasi pembelian, layanan bengkel, dan footer kontak.
- Menambahkan foto demo sparepart otomotif untuk kampas rem, filter udara, busi, oli mesin, aki, shock absorber, cakram rem, dan filter oli.
- Menambahkan banner visual pengambilan di bengkel. Tidak ada alamat pengiriman atau pilihan kurir.
- Menampilkan transfer Bank BJB dan tunai di bengkel sebagai pilihan pembayaran. Aplikasi belum terhubung ke API perbankan atau payment gateway.
- Jika database belum tersedia atau katalog belum berisi produk aktif, beranda menampilkan delapan produk demo. Data demo hanya untuk tampilan dan tidak disimpan ke database.
- Memperbarui komponen gambar produk bersama agar gambar demo juga tampil pada katalog pelanggan dan halaman produk admin selama admin belum mengunggah foto aktual.
- Memperbarui tampilan login dan navigasi sidebar agar konsisten dengan identitas visual baru.


## Penyempurnaan kontak, galeri, peta, dan pembayaran

- Galeri aktivitas menggunakan empat foto dokumentasi asli yang diekstrak dari halaman Our Gallery pada Company Profile Pandawa Motor. Foto generatif/AI pada galeri aktivitas dihapus.
- Mengganti banner hero yang sebelumnya berupa visual generatif dengan kolase tiga foto asli dari galeri Company Profile. Foto hero dan foto aktivitas kini menggunakan dokumentasi bengkel yang disediakan perusahaan.
- Mengubah label galeri agar sesuai dengan isi foto asli: pemeriksaan mesin, spooring dan balancing, pemeriksaan kendaraan, serta perawatan kendaraan pada lift servis.
- Menata ulang bagian bawah beranda menjadi tiga panel: layanan bengkel, kontak dengan ikon Instagram/WhatsApp/telepon/email, serta lokasi bengkel.
- Menambahkan peta Google Maps interaktif melalui JavaFX WebView di dalam aplikasi dan tombol petunjuk arah eksternal sebagai cadangan. Peta membutuhkan koneksi internet.
- Memperbarui footer dengan logo kontak dan tautan langsung untuk Instagram, WhatsApp, telepon, dan email.
- Menghapus pilihan QRIS dari alur checkout baru. Metode pembayaran baru adalah transfer Bank BJB atau tunai di bengkel.
- Menampilkan rekening BJB 0014233911001 atas nama CV Pandawa Motor pada checkout, dengan tombol salin rekening.
- Memperbarui halaman Profil Bengkel, README, dan catatan verifikasi agar sesuai dengan rekening dan metode pembayaran baru.


## Foto dokumentasi asli dan akun pembeli demo

- Mengganti seluruh foto galeri aktivitas generatif dengan foto dokumentasi asli Pandawa Motor dari Company Profile halaman 4. File galeri disimpan sebagai aset lokal agar tampil tanpa koneksi internet.
- Menghapus aset foto bengkel generatif yang tidak lagi digunakan. Foto katalog sparepart demo tetap berupa ilustrasi produk otomotif untuk data simulasi, bukan foto stok aktual atau dokumentasi aktivitas bengkel.
- Menambahkan pembuatan akun pembeli demo secara otomatis saat database pertama kali terhubung. Akun dibuat hanya jika email belum terdaftar dan aplikasi tidak mengubah akun yang sudah ada.
- Menambahkan panel akun demo pada halaman Login Pembeli dengan tombol Isi otomatis.
- Kredensial demo: `pembeli.demo@pandawamotor.local` / `Demo@123`. Akun hanya untuk pengujian lokal dan perlu dihapus atau diganti sebelum operasional.


## Redesain pengalaman login dan area pengguna

- Mengganti dua tombol login terpisah pada beranda publik menjadi satu tombol **Daftar / Login**. Tombol tersebut membuka dua pilihan akun, yaitu Pembeli dan Penjual. Registrasi tetap hanya tersedia untuk Pembeli.
- Menegaskan bahwa role teknis `ADMIN` merupakan akun **Penjual**. Aplikasi hanya menyediakan dua jenis akun dan dua akun demo.
- Menambahkan pengisian otomatis akun demo Penjual pada halaman login, menggunakan `admin@pandawamotor.local` / `Admin@123`. Akun Pembeli tetap `pembeli.demo@pandawamotor.local` / `Demo@123`.
- Mengganti workspace Pembeli dari sidebar sempit menjadi navigasi horizontal bergaya storefront. Dashboard Pembeli kini menempatkan rekomendasi sparepart, ringkasan keranjang/pesanan/booking, dan pintasan layanan sebagai fokus utama.
- Memperbaiki sidebar Penjual dengan lebar tetap, logo yang tidak meregang, label menu yang terbaca, serta penanda role Penjual.
- Menambahkan badge jumlah item pada tombol keranjang, animasi pulse ketika produk masuk keranjang, mini-cart berisi item/subtotal, serta tombol **Lihat Keranjang** dan **Checkout** langsung dari mini-cart.
- Merapikan halaman keranjang dengan keadaan kosong, ringkasan total, ubah jumlah, hapus item, dan tombol checkout yang nonaktif ketika keranjang kosong.
- Memindahkan footer kontak ke akhir konten scroll beranda. Footer tidak lagi menempel pada bawah jendela atau menutupi konten ketika pengguna menggulir halaman.
- Menghapus nomor rekening BJB dari seluruh tampilan publik. Beranda hanya menyebut **Transfer** dan **Tunai di Bengkel**. Nomor rekening ditampilkan setelah Pembeli login dan memilih transfer pada checkout.
- Menyesuaikan ukuran jendela aplikasi berdasarkan ukuran layar agar header dan navigasi tidak terpotong pada resolusi yang lebih kecil.


## Penyempurnaan dashboard setelah login

- Menata ulang dashboard pembeli sebagai storefront belanja: hero dengan foto bengkel, pencarian cepat, kategori produk, ringkasan keranjang/pesanan/booking, kartu rekomendasi sparepart, informasi pengambilan dan pembayaran, serta ringkasan aktivitas akun.
- Menyempurnakan kartu produk dengan foto lokal, nama produk yang membungkus baris, harga yang menonjol, informasi stok, tombol detail, dan tombol tambah ke keranjang.
- Memperbaiki posisi mini-cart agar panel terbuka ke sisi kiri dari tombol keranjang dan tidak terpotong di tepi kanan jendela. Mini-cart menyediakan Lihat Keranjang dan Checkout.
- Memperbaiki rasio logo horizontal Pandawa Motor pada header pembeli dan sidebar penjual agar tidak gepeng atau terpotong.
- Menambahkan konstruktor injeksi dependensi pada AppContext untuk mendukung pengujian UI terisolasi tanpa mengubah alur DAO default aplikasi.
- Dashboard pembeli dan penjual diuji dengan data simulasi melalui GUI Swing pada Xvfb. Data pada screenshot adalah data contoh, bukan data transaksi produksi.


## Audit tata letak, gambar, dan dashboard (11 Desember 2026)

- Mengubah panel dokumen vertikal agar mengikuti lebar viewport dan hanya menggulir secara vertikal. Perubahan ini mengurangi overflow horizontal yang sebelumnya memotong kartu, tabel, navigasi, dan panel informasi.
- Mengubah grid produk publik dan katalog pembeli agar jumlah kolom menyesuaikan lebar jendela. Pada lebar desktop besar, katalog menampilkan empat kolom; pada jendela lebih sempit, grid turun menjadi tiga atau dua kolom.
- Mengubah strip kategori halaman publik menjadi grid responsif agar seluruh kategori tetap terlihat pada layar laptop yang lebih kecil.
- Memperbesar ruang panel informasi pembelian dan layanan supaya deskripsi, pilihan pembayaran, dan tombol booking tidak terpotong.
- Memperbaiki pemetaan foto berdasarkan nama produk terlebih dahulu, kemudian kategori. Aplikasi mengabaikan path katalog lama yang tidak cocok dengan produk sehingga produk kategori kaki-kaki tidak lagi memakai foto aki.
- Menambahkan aset foto produk demo beresolusi lebih tinggi yang diproses dari foto produk yang sudah ada. Gambar mempertahankan rasio aspek dan memenuhi frame tanpa meregangkan objek.
- Menstabilkan state tombol dan navigasi. Border aktif dan tidak aktif memiliki ketebalan sama, efek rollover/focus bawaan yang menggeser visual dinonaktifkan, dan ukuran komponen tetap.
- Mengganti simbol keranjang berbasis karakter dengan ikon trolley vektor agar konsisten di Windows dan Linux.
- Memperbesar dialog pilihan akun dan menyusun ulang kartu Pembeli/Penjual. Ikon menggunakan gambar vektor, teks membungkus otomatis, dan tombol tampil utuh.
- Menata ulang header pembeli menjadi dua baris agar logo, navigasi, keranjang, dan tombol keluar tidak saling menekan pada resolusi laptop.
- Menyederhanakan dashboard Pembeli agar fokus pada katalog, kategori, keranjang, pesanan, dan booking. Panel informasi bengkel yang berulang dihapus dari dashboard pembeli.
- Menata dashboard Penjual dengan enam indikator operasional dan grafik pendapatan lunas enam bulan. Grafik menggunakan agregasi transaksi lunas dari database; data pada preview hanya simulasi.
- Menyesuaikan dashboard, kartu produk, dialog, dan mini-cart agar tidak menghasilkan scrollbar horizontal pada ukuran uji 1024×768 dan 1440×820.
- Menambahkan preview baru di `docs/previews`: beranda publik, pilihan akun, dashboard pembeli, dashboard penjual, dan mini-cart.

- Menyederhanakan beranda Pembeli lebih lanjut: menghapus kartu ringkasan yang berulang dan tombol hero yang menduplikasi navigasi. Halaman setelah login kini langsung mengarahkan perhatian ke kategori dan rekomendasi sparepart.
- Memadatkan hero, kategori, dan kartu produk Pembeli agar satu baris kartu produk pertama beserta tombol Detail dan Keranjang terlihat utuh pada tinggi jendela laptop.
- Memadatkan KPI dan kartu grafik dashboard Penjual agar grafik pendapatan enam bulan terlihat sejak halaman dashboard dibuka pada resolusi laptop.

## Revisi beranda dan profil perusahaan berbasis Company Profile

- Menyusun ulang beranda menjadi urutan yang lebih jelas: hero dengan foto dokumentasi asli, ringkasan layanan dan alur pemesanan, kategori dan pencarian produk, produk lainnya, lalu layanan, kontak, serta lokasi bengkel.
- Memindahkan pencarian produk dari hero ke bagian Produk Unggulan agar pencarian berada dekat dengan katalog.
- Memindahkan profil perusahaan dan galeri dari Beranda ke halaman khusus Tentang Kami.
- Menyusun halaman Tentang Kami berdasarkan Company Profile: About Us, tanggal pendirian dan pendiri, Vehicle Service, Spare-Part, Legality Data, Our Client, dan Our Gallery.
- Menggunakan enam foto dokumentasi perusahaan yang sudah tersedia di resource project. Tidak menambahkan foto bengkel hasil generasi AI.
- Mengganti peta embed yang menampilkan pesan error dengan foto dokumentasi bengkel dan tombol Google Maps eksternal. Dependensi JavaFX WebView dihapus karena tidak lagi digunakan.
- Memperbaiki status aktif navigasi dan memastikan menu Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak menuju bagian atau halaman yang sesuai.
- Uji kompilasi `javac --release 17` dan uji tampilan Swing dengan Xvfb berhasil. Preview: `docs/previews/beranda-publik-v2.png`, `docs/previews/beranda-publik-bawah-v2.png`, `docs/previews/profil-perusahaan-v2.png`, `docs/previews/profil-perusahaan-tengah-v2.png`, dan `docs/previews/profil-perusahaan-bawah-v2.png`.


## Pemisahan halaman navigasi dan pembaruan kontak (11 Desember 2026)

- Memendekkan Beranda menjadi hero, ringkasan keunggulan, pintasan utama, dan footer. Bagian katalog, layanan, profil perusahaan, serta kontak tidak lagi ditumpuk dalam satu halaman panjang.
- Mengubah menu **Sparepart**, **Layanan Bengkel**, **Tentang Kami**, dan **Kontak** agar masing-masing membuka halaman tersendiri. Perpindahan halaman selalu memulai viewport pada bagian atas halaman tujuan, sehingga menu Kontak tidak lagi kembali ke Beranda atau bergantung pada posisi scroll.
- Membuat halaman Kontak dengan informasi telepon, WhatsApp, email, Instagram, alamat, pratinjau peta OpenStreetMap, dan tombol petunjuk arah Google Maps. Peta mengambil koordinat alamat bengkel melalui Nominatim dan memuat tile OpenStreetMap saat koneksi internet tersedia. Jika layanan peta tidak tersedia, panel menampilkan pratinjau peta offline sebagai fallback.
- Menghapus bagian Legality Data dari halaman Tentang Kami. Sebagai gantinya, halaman profil menampilkan grid logo klien yang dipotong dari bagian Our Client pada Company Profile Pandawa Motor.
- Menggunakan satu foto dokumentasi bengkel untuk hero Beranda agar tidak terlihat seperti kolase yang padat.
- Menguji navigasi Beranda, Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak melalui GUI Swing. Seluruh source Java berhasil dikompilasi dengan `javac --release 17`.



## Penyempurnaan tampilan publik (11 Desember 2026)

- Merapikan Beranda dengan hero yang lebih tegas, foto dokumentasi kendaraan, tiga ringkasan layanan, daftar layanan bengkel, dan tiga pintasan yang dapat langsung membuka halaman terkait.
- Memperbaiki proporsi dan jarak elemen pada kartu pintasan agar judul, deskripsi, dan tombol tampil utuh.
- Merapikan halaman Kontak. Kanal telepon, WhatsApp, email, dan Instagram kini memakai baris yang konsisten, pemisah visual, dan petunjuk tindakan. Panel lokasi menempatkan alamat, peta, dan tombol Google Maps dalam urutan yang jelas.
- Menyederhanakan footer menjadi empat area yang teratur: identitas Pandawa Motor, alamat, kontak, dan media sosial. Ukuran logo, teks, serta ikon dibuat lebih seimbang.
- Memendekkan halaman Profil Perusahaan. Halaman kini langsung menampilkan ringkasan perusahaan, dua kelompok layanan, grid logo organisasi/instansi yang ringkas, dan tiga foto kegiatan.
- Menghapus penggunaan label “Klien Kami” pada tampilan. Dokumen sumber menyebut bagian tersebut “Our Client”, tetapi tidak menjelaskan adanya perjanjian kerja sama formal. Antarmuka memakai judul netral “Instansi & Perusahaan” agar tidak membuat klaim hubungan bisnis yang belum terverifikasi.
- Menata ulang 12 logo yang sudah ada menjadi strip dua baris. Tidak menambahkan logo baru atau mengubah identitas organisasi.


## Penyesuaian proporsi Beranda dan profil perusahaan

- Mengganti foto hero Beranda dengan mobil putih asli yang diekstrak dari sampul Company Profile Pandawa Motor. Aset menggunakan mask transparansi asli dari PDF, bukan gambar AI.
- Mengurangi tinggi hero, jarak antarkomponen, ukuran kartu keunggulan, dan padding panel layanan/katalog agar ruang layar lebih efisien.
- Menaikkan ukuran beberapa teks deskripsi dan label agar tetap mudah dibaca pada ukuran kartu yang lebih ringkas.
- Mengubah tombol hero dari dua tombol selebar kolom menjadi tombol berukuran wajar yang sejajar di sisi kiri.
- Menghapus seluruh bagian Instansi & Perusahaan dari halaman Tentang Kami beserta aset strip logo yang hanya dipakai oleh bagian tersebut.


## Revisi akun pelanggan dan admin v10 (12 Desember 2026)

- Menghapus menu navigasi yang berulang pada footer Beranda publik. Navigasi tetap tersedia pada header.
- Mengganti teks tombol katalog menjadi **Lihat Semua Produk** agar tidak mengulang label Sparepart.
- Memadatkan kartu produk pelanggan dan mengurangi jarak antara foto, informasi harga, tombol Detail, dan Keranjang. Filter kategori tetap menggunakan dropdown dan menampilkan daftar pilihan dengan batas baris yang nyaman.
- Menata ulang dialog checkout agar ringkasan item, subtotal, biaya pemasangan, total, opsi pengambilan, dan metode pembayaran tampil dalam panel yang rapi dan dapat digulir.
- Menambahkan biaya pemasangan yang dapat admin atur dari halaman Layanan Bengkel. Biaya masuk ke total transaksi dan tersimpan sebagai nilai historis pada pesanan.
- Menambahkan unggah bukti transfer JPG/JPEG/PNG dari menu Pesanan Saya. Status menjadi MENUNGGU VERIFIKASI dan hanya admin yang menetapkan LUNAS setelah memeriksa pembayaran.
- Memindahkan tombol Tambah Produk dan Tambah Layanan ke kelompok tombol tindakan dekat Edit dan Detail.
- Memperbaiki input harga layanan agar menerima nominal rupiah lebih dari dua digit dan mendukung pemisah ribuan saat paste.
- Menambahkan migrasi database untuk biaya pemasangan, bukti transfer, status verifikasi, dan pengaturan biaya pemasangan.
- Validasi kompilasi: seluruh source Java berhasil dikompilasi dengan `javac --release 17`. Maven dan MySQL tidak tersedia pada lingkungan validasi ini, sehingga package Maven dan uji transaksi database belum dapat dijalankan.


## Penyempurnaan antarmuka admin dan pelanggan v11 (12 Desember 2026)

- Memperlebar tombol Tambah Produk dan Tambah Layanan serta merapikan kelompok filter dan tindakan agar sejajar.
- Mengganti foto hero akun pelanggan dengan foto kendaraan tanpa nomor pelat yang dapat dibaca.
- Menghitung ulang jumlah kolom dan tinggi grid katalog setiap kali pelanggan mengubah pencarian atau kategori.
- Mengganti input harga layanan dan tarif pemasangan menjadi spinner rupiah dengan kenaikan Rp1.000 dan format pemisah ribuan.
- Memperjelas perbedaan harga setiap layanan dengan tarif tambahan pemasangan sparepart pada checkout.
- Menampilkan harga layanan aktual di katalog pelanggan jika admin sudah menetapkan tarif.
- Menata ulang grafik laporan penjualan dengan skala rupiah yang lebih proporsional dan mengurangi label nol yang berulang.
- Menambahkan migrasi untuk memastikan `services.price` memakai `DECIMAL(15,2)`.


## Perapian halaman pesanan dan verifikasi estimasi layanan v13 (12 Desember 2026)

- Meratakan tiga kartu ringkasan pada halaman Riwayat Pesanan pelanggan dan Manajemen Pesanan admin agar menggunakan seluruh lebar area konten.
- Menyatukan pencarian, filter status, dan tombol tindakan dalam toolbar responsif yang rata kiri.
- Memperjelas perbedaan tombol **Edit estimasi** untuk harga jasa layanan dan **Tarif pasang sparepart** untuk biaya tambahan checkout.
- Menambahkan pembacaan ulang dan verifikasi nominal dari database setelah admin menyimpan harga layanan. Aplikasi tidak menampilkan notifikasi berhasil jika nominal yang tersimpan tidak cocok.
- Memperbaiki migrasi agar menambahkan kolom `services.price` jika belum tersedia dan memastikan tipe `DECIMAL(15,2)`.
- Menguji tampilan halaman pesanan pelanggan, admin, dan pengelolaan layanan dengan data simulasi. Kompilasi Java 17 berhasil. Pengujian MySQL langsung dan build Maven masih perlu dilakukan pada komputer target.
