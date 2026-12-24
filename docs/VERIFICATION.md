# Catatan Verifikasi Build

## Pemeriksaan yang berhasil

- Seluruh source Java berhasil dikompilasi dengan `javac --release 17` pada Java 21. Kompilasi menggunakan stub BCrypt sementara hanya untuk pemeriksaan sintaks; paket operasional tetap menggunakan dependency Maven BCrypt.
- Beranda publik, halaman pilihan akun, halaman Login Pembeli, halaman Login Penjual, dan shell area Pembeli/Penjual berhasil dijalankan dalam uji GUI berbasis Xvfb pada resolusi 1280×1024.
- Uji GUI menampilkan katalog demo ketika koneksi MySQL tidak tersedia.
- Foto demo sparepart, logo Pandawa Motor, kolase hero dari dokumentasi asli, dan foto galeri dari Company Profile tersedia di resource aplikasi.
- Struktur Maven, konfigurasi, resource gambar, file SQL, dan migrasi kompatibilitas database tersedia di dalam project.
- Alur kode checkout tetap menyimpan pilihan metode pembayaran dan permintaan pemasangan pada tabel pesanan.

## Pemeriksaan yang belum dapat dilakukan di lingkungan pembuatan

- `mvn clean package` belum dijalankan karena Apache Maven tidak tersedia pada lingkungan pembuatan.
- Koneksi JDBC dan alur transaksi belum diuji terhadap server MySQL aktif karena server MySQL tidak tersedia pada lingkungan pembuatan.
- Source code membuat dua akun demo ketika database pertama kali terhubung: akun Penjual `admin@pandawamotor.local` / `Admin@123` dan akun Pembeli `pembeli.demo@pandawamotor.local` / `Demo@123`. Login akun demo, registrasi, checkout transfer BJB/tunai, pilihan ambil atau pasang, booking, dan pengelolaan data belum diuji end-to-end dengan database aktif.
- Transfer Bank BJB ditampilkan menggunakan rekening pada Company Profile: 0014233911001 a.n. CV Pandawa Motor. Admin memverifikasi transfer secara manual.
- Kartu lokasi menampilkan foto dokumentasi bengkel dan alamat. Tombol petunjuk arah membuka Google Maps pada browser sistem; fitur ini memerlukan koneksi internet.

## Langkah verifikasi di komputer pengguna

1. Import `database/pandawa_motor.sql` ke MySQL.
2. Salin `config/db.properties.example` menjadi `config/db.properties`.
3. Isi kredensial MySQL.
4. Jalankan `mvn clean package`.
5. Jalankan `java -jar target/PandawaMotorECommerce.jar`.
6. Pastikan beranda publik tampil sebelum login dan katalog menampilkan data dari database.
7. Setelah aplikasi pertama kali berhasil terhubung ke MySQL, aplikasi membuat akun demo Penjual dan Pembeli jika email belum terdaftar. Gunakan `admin@pandawamotor.local` / `Admin@123` atau `pembeli.demo@pandawamotor.local` / `Demo@123`. Kedua halaman login menyediakan tombol Isi akun demo.
8. Uji pilihan Daftar / Login, katalog publik, registrasi Pembeli, produk, mini-cart, keranjang, checkout dengan transfer Bank BJB dan tunai, salin rekening, handoff WhatsApp untuk bukti transfer, opsi ambil atau pasang, booking, perubahan status pembayaran, dan riwayat stok.


## Verifikasi revisi navigasi dan mini-cart

- Beranda publik menampilkan satu tombol Daftar / Login dan membuka pilihan Pembeli atau Penjual.
- Nomor rekening BJB tidak muncul pada beranda publik, kartu informasi pembelian, maupun strip pembayaran publik.
- Footer berada di bagian akhir konten scroll, bukan pada area SOUTH tetap.
- Shell Pembeli menggunakan navigasi horizontal dan shell Penjual menggunakan sidebar dengan lebar tetap.
- Tombol keranjang menyediakan badge jumlah item, mini-cart, aksi checkout, dan animasi pulse setelah produk ditambahkan.
- Kompilasi source Java 17 berhasil. Apache Maven dan server MySQL tidak tersedia pada lingkungan pembuatan, sehingga build Maven dan uji transaksi/database end-to-end harus dilakukan di komputer pengguna.


## Verifikasi dashboard setelah login (data simulasi)

- Kompilasi seluruh source Java dengan `javac --release 17` berhasil setelah pembaruan dashboard.
- Dashboard Pembeli berhasil dibuka dengan data simulasi: 8 produk, 2 item keranjang, 2 pesanan, dan 2 booking.
- Mini-cart berhasil ditampilkan dengan daftar item, subtotal, tombol Lihat Keranjang, dan Checkout. Posisi panel diperbaiki agar tidak terpotong pada sisi kanan layar.
- Dashboard Penjual berhasil dibuka dengan data simulasi statistik, pesanan terbaru, dan booking terbaru.
- Logo Pandawa Motor pada header Pembeli dan sidebar Penjual menggunakan rasio aspek asli.
- Pengujian GUI menggunakan data simulasi hanya memvalidasi tampilan dan interaksi UI. Pengujian login, transaksi, dan sinkronisasi data tetap memerlukan MySQL aktif.
- Build Maven belum dijalankan karena Apache Maven tidak tersedia pada lingkungan pengembangan ini.


## Verifikasi audit UI terbaru

### Pemeriksaan yang berhasil

- Seluruh source Java dikompilasi ulang dengan `javac --release 17` tanpa error.
- Uji GUI Swing berbasis Xvfb dilakukan dengan DAO simulasi pada ukuran 1440×752 dan 1024×768.
- Beranda publik menampilkan empat kartu produk unggulan pada desktop besar dan dua kolom pada jendela yang lebih kecil. Seluruh tujuh kategori terlihat pada ukuran uji 1024×768.
- Panel informasi pembelian menampilkan tiga keterangan secara utuh; panel layanan menampilkan seluruh tombol booking.
- Foto produk demo dipetakan berdasarkan nama/kategori dan tidak menggunakan path katalog lama yang tidak cocok. Ikon keranjang memakai trolley vektor.
- Dialog pilihan akun menampilkan kedua kartu, deskripsi, dan tombol secara utuh.
- Dashboard Pembeli menampilkan hero, pencarian, kategori, dan rekomendasi produk. Kartu ringkasan berulang dan panel informasi bengkel yang tidak diperlukan di dashboard Pembeli dihapus.
- Dashboard Penjual menampilkan enam KPI dan grafik pendapatan lunas enam bulan. Tata letak dipadatkan agar grafik terlihat pada tinggi jendela laptop.
- Mini-cart menampilkan daftar item, jumlah, subtotal, tombol Lihat Keranjang, dan Checkout.
- Preview GUI menggunakan data simulasi. File preview tersimpan di `docs/previews`.

### Batas pengujian

- Apache Maven dan server MySQL tidak tersedia pada lingkungan pembuatan. Karena itu, `mvn clean package`, koneksi JDBC nyata, autentikasi terhadap MySQL, checkout, booking, serta laporan penjualan dari data produksi belum diuji end-to-end.
- Grafik pada screenshot dashboard Penjual menggunakan data simulasi. Saat aplikasi berjalan dengan database aktif, grafik membaca total transaksi dengan status pembayaran `LUNAS`.
- Foto katalog HD adalah aset demo otomotif. Foto tersebut bukan bukti stok atau foto produk aktual perusahaan.
- Tombol Google Maps membuka browser sistem dan memerlukan koneksi internet.

### Preview terbaru

- `previews/beranda-publik-refined.png`
- `previews/pilihan-akun-refined.png`
- `previews/dashboard-pembeli-demo.png`
- `previews/dashboard-penjual-demo.png`
- `previews/mini-cart-pembeli-demo.png`
- Pemeriksaan tambahan pada 1024×768 juga berhasil: navigasi Pembeli, kartu produk, KPI Penjual, dan grafik penjualan tetap berada di dalam lebar jendela. Screenshot tersedia sebagai `dashboard-pembeli-1024.png` dan `dashboard-penjual-1024.png`.


## Revisi beranda publik dan halaman profil perusahaan

### Perubahan UI

- Beranda disusun ulang dengan hero dua kolom yang memakai foto dokumentasi bengkel dari aset project, strip informasi ringkas, kategori dan pencarian produk dalam satu area, lalu bagian layanan, kontak, dan lokasi.
- Pencarian dipindahkan dari hero ke bagian Produk Unggulan agar fungsi pencarian dekat dengan katalog.
- Bagian Tentang Perusahaan dan galeri tidak lagi muncul di Beranda. Menu Tentang Kami membuka halaman profil perusahaan terpisah.
- Halaman profil memuat About Us, Our Service, Legality Data, Our Client, dan Our Gallery. Informasi legal dan daftar klien mengikuti Company Profile Pandawa Motor.
- Galeri memakai foto dokumentasi kendaraan dan bengkel yang sudah tersedia di resource project. Revisi ini tidak menambahkan gambar bengkel hasil generasi AI.
- Kartu lokasi tidak lagi memuat WebView peta yang dapat menampilkan pesan error embed. Kartu memakai foto dokumentasi dan tombol untuk membuka Google Maps pada browser.
- Navigasi Beranda, Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak mengarah ke halaman atau bagian yang sesuai.

### Pemeriksaan

- Seluruh source Java berhasil dikompilasi dengan `javac --release 17`.
- Beranda dan halaman Tentang Kami berhasil dibuka dalam uji GUI Swing berbasis Xvfb.
- Preview hasil revisi tersimpan di `previews/beranda-publik-v2.png`, `previews/profil-perusahaan-v2.png`, dan `previews/profil-perusahaan-bawah-v2.png`.
- Build Maven dan uji transaksi MySQL tetap memerlukan Maven serta server MySQL pada komputer pengguna.


## Verifikasi navigasi terpisah dan halaman Kontak (11 Desember 2026)

### Pemeriksaan yang berhasil

- Seluruh source Java berhasil dikompilasi dengan `javac --release 17`.
- Beranda, Katalog Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak berhasil dibuka sebagai halaman terpisah melalui GUI Swing berbasis Xvfb.
- Menu Kontak membuka halaman Kontak pada posisi paling atas. Menu tidak lagi memakai scroll anchor pada Beranda.
- Halaman Kontak menampilkan kanal komunikasi, alamat bengkel, panel peta, dan tombol Google Maps. Uji lingkungan offline menampilkan fallback peta. Pemuatan tile OpenStreetMap memerlukan koneksi internet dan belum dapat diverifikasi dari lingkungan pembuatan yang tidak memiliki akses DNS eksternal.
- Bagian Legality Data sudah dihapus dari halaman profil. Grid logo klien menggunakan logo yang diekstrak dari halaman Our Client pada Company Profile Pandawa Motor.

### Batas pengujian

- Pemuatan tile OpenStreetMap secara online perlu diuji kembali pada komputer pengguna yang memiliki koneksi internet.
- Build Maven dan integrasi MySQL tetap perlu diuji pada komputer pengguna karena Apache Maven dan server MySQL tidak tersedia pada lingkungan pembuatan.


## Verifikasi penyempurnaan visual Beranda, Kontak, dan Profil (11 Desember 2026)

### Pemeriksaan yang berhasil

- `PublicHomeFrame.java` berhasil dikompilasi dengan `javac --release 17`.
- Beranda diuji melalui GUI Swing berbasis Xvfb. Hero, ringkasan layanan, daftar layanan, tiga pintasan, dan footer tampil tanpa komponen yang terpotong.
- Halaman Kontak diuji melalui GUI Swing. Baris telepon, WhatsApp, email, Instagram, alamat, peta, dan tombol Google Maps tampil dalam dua kolom.
- Halaman Profil Perusahaan diuji melalui GUI Swing. Bagian legalitas tidak tampil. Profil lebih ringkas dan menampilkan ringkasan perusahaan, layanan, 12 logo organisasi, galeri foto ringkas, serta footer.
- Uji klik menu Kontak menghasilkan halaman Kontak pada posisi scroll `0`.
- Uji tambahan pada ukuran 1024×768 memastikan kedua tombol hero tetap terlihat, grid logo menyesuaikan lebar jendela, dan alamat email tampil utuh pada halaman Kontak.
- Screenshot terbaru tersimpan di `previews/beranda-publik-v4.png`, `previews/kontak-lokasi-v4.png`, `previews/profil-perusahaan-v4.png`, serta screenshot responsif berukuran 1024×768.

### Batas pengujian

- Uji peta pada lingkungan pembuatan berjalan dalam kondisi offline sehingga panel menampilkan fallback. Pemuatan tile OpenStreetMap dan akurasi lokasi harus diperiksa kembali pada komputer yang memiliki akses internet.
- Kompilasi yang dijalankan secara langsung mencakup kelas `PublicHomeFrame.java` dengan classpath hasil kompilasi project sebelumnya. Build Maven lengkap dan integrasi MySQL belum diuji karena Maven dan server MySQL tidak tersedia.


## Verifikasi integrasi Beranda publik v5

- Seluruh source Java berhasil dikompilasi dengan `javac --release 17` tanpa error.
- Beranda versi terbaru diuji melalui GUI Swing pada resolusi 1024×768 dan 1600×1000.
- Hero menggunakan foto dokumentasi bengkel asli (`pandawa-home-hero.jpg`) yang telah di-crop sehingga nomor polisi tidak terlihat.
- Beranda menampilkan empat keunggulan, ringkasan enam layanan, dan pintasan katalog sparepart.
- Panel nomor telepon, WhatsApp, email, Instagram, serta lokasi tidak lagi tampil di Beranda. Informasi tersebut tetap tersedia di halaman Kontak.
- Footer disederhanakan agar tidak mengulang alamat dan detail kontak.
- Uji klik menu Kontak berhasil. Halaman Kontak terbuka dengan posisi scroll `0`.
- Halaman Beranda, Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak berhasil dibuka pada uji GUI.
- Apache Maven dan server MySQL tidak tersedia pada lingkungan ini. Karena itu, pembuatan JAR Maven, koneksi MySQL, dan alur transaksi end-to-end masih perlu diuji pada komputer pengguna.


## Verifikasi revisi v15 (12 Desember 2026)

### Pemeriksaan yang berhasil

- Seluruh 28 file source Java berhasil dikompilasi menggunakan `javac --release 17`.
- Proses penyimpanan kategori produk kini meminta generated keys secara benar.
- Form produk memeriksa kode, nama, kategori, format harga rupiah, dan jumlah stok sebelum membuat objek produk.
- Tabel Booking Servis, Pesanan, dan Layanan Bengkel memakai lebar kolom eksplisit serta scroll horizontal untuk mencegah kolom saling menyempit.
- Renderer teks tabel menghitung tinggi baris dari isi sel, dengan batas tinggi yang lebih longgar.
- Bukti transfer baru memakai direktori data permanen di luar folder source/build. Resolver juga mencari path relatif dari versi sebelumnya.
- Admin dapat memilih ulang file bukti yang hilang melalui tombol `Pulihkan bukti`. Fitur ini hanya memperbarui lokasi file, bukan status transaksi.

### Batas pengujian

- Apache Maven dan server MySQL tidak tersedia pada lingkungan pembuatan. Karena itu, `mvn clean package`, query generated key pada MySQL aktif, transaksi penyimpanan produk, dan alur pemulihan bukti pada database nyata belum diuji end-to-end.
- Kompilasi Java memverifikasi sintaks dan tipe source, bukan tampilan GUI pada komputer pengguna.
- Jika file bukti lama benar-benar terhapus dari komputer, aplikasi tidak dapat membuat ulang foto tersebut dari catatan database. Admin perlu memilih file asli yang masih tersedia atau meminta pelanggan mengunggah ulang.
