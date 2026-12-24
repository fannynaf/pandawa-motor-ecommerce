# Pandawa Motor E-Commerce (Spring Boot Backend Edition)

Aplikasi desktop Java dengan antarmuka **Java Swing + FlatLaf** dan engine back-end **Spring Boot 3.4** untuk katalog publik sparepart, transaksi pembelian dengan pengambilan di bengkel, pilihan pemasangan, booking servis, dan administrasi PT. Pandawa Motor Kemakmuran.

## Teknologi

- **Front-End**: Java Swing + FlatLaf 3.4.1
- **Back-End Framework**: Spring Boot 3.4.1 (`@SpringBootApplication`, Dependency Injection, `@Service`, `@Repository`, `@Transactional`)
- **Data Access & Connection Pool**: Spring JDBC (`JdbcTemplate`) + HikariCP + MySQL Connector/J
- **Security**: Spring Security Crypto (`BCryptPasswordEncoder`) untuk hashing password
- **Database**: MySQL 8.x / MariaDB
- **Bahasa & Build Tool**: Java 17 + Apache Maven

## 1. Persiapan

Pastikan komputer memiliki:

1. JDK 17 atau lebih baru.
2. Apache Maven 3.9 atau lebih baru.
3. MySQL Server 8.x, atau XAMPP dengan MySQL/MariaDB yang kompatibel.
4. NetBeans atau Visual Studio Code dengan Extension Pack for Java.

## 2. Membuat database

1. Jalankan MySQL.
2. Buka phpMyAdmin atau MySQL Workbench.
3. Import file `database/pandawa_motor.sql`.
4. Pastikan database `pandawa_motor_db` berhasil dibuat.

Aplikasi menjalankan migrasi kompatibilitas untuk menambahkan kolom opsi pemasangan, biaya pemasangan, bukti pembayaran, status verifikasi pembayaran, estimasi biaya booking servis, tabel pengaturan, serta menambahkan kolom harga layanan jika belum tersedia dan memastikan tipenya `DECIMAL(15,2)`. Estimasi biaya booking disimpan sebagai snapshot saat pelanggan mengirim booking agar riwayat tidak berubah ketika admin memperbarui tarif layanan. Jika akun MySQL tidak memiliki izin `ALTER TABLE`, jalankan berkas migrasi pada folder `database/migrations` sesuai urutan nomor 001 sampai 006 dengan akun yang memiliki izin tersebut.

Alternatif melalui terminal:

```bash
mysql -u root -p < database/pandawa_motor.sql
```

## 3. Konfigurasi koneksi

Salin `config/db.properties.example` menjadi `config/db.properties`.

Sesuaikan dengan konfigurasi MySQL lokal:

```properties
db.url=jdbc:mysql://localhost:3306/pandawa_motor_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
db.username=root
db.password=
```

Jangan membagikan file `config/db.properties` jika berisi password database. File ini masuk ke `.gitignore`.

Alternatif, aplikasi menerima environment variable berikut:

- `PANDAWA_DB_URL`
- `PANDAWA_DB_USERNAME`
- `PANDAWA_DB_PASSWORD`

## 4. Menjalankan aplikasi

Dari folder project, jalankan:

```bash
mvn clean package
java -jar target/PandawaMotorECommerce.jar
```

Atau gunakan `run.bat` pada Windows dan `run.sh` pada Linux/macOS.

## 5. Membuka di NetBeans

1. Extract ZIP.
2. Buka NetBeans.
3. Pilih **File > Open Project**.
4. Pilih folder `PandawaMotorECommerce` yang berisi `pom.xml`.
5. Tunggu Maven mengunduh seluruh dependency.
6. Jalankan class `id.pandawamotor.Main`.

## 6. Membuka di Visual Studio Code

1. Install JDK 17 dan Extension Pack for Java.
2. Buka folder `PandawaMotorECommerce`.
3. Pastikan VS Code mengenali project Maven.
4. Tunggu dependency selesai dimuat.
5. Jalankan `src/main/java/id/pandawamotor/Main.java` atau jalankan perintah Maven dari terminal.

## 7. Akun admin awal

Saat aplikasi pertama kali terhubung ke database, aplikasi membuat akun Penjual jika akun tersebut belum tersedia. Role teknis pada database tetap `ADMIN`, tetapi pengguna melihatnya sebagai **Penjual**.

| Field | Nilai |
|---|---|
| Jenis akun | Penjual |
| Email | `admin@pandawamotor.local` |
| Password awal | `Admin@123` |

Segera ganti password awal sebelum penggunaan operasional. Fitur ubah password tersedia pada halaman Profil Bengkel. Aplikasi menyimpan password menggunakan BCrypt, bukan plaintext.

Selain akun admin, aplikasi membuat satu akun pembeli demo secara otomatis saat pertama kali berhasil terhubung ke database. Akun ini memudahkan pengujian halaman pelanggan tanpa perlu registrasi manual.

| Field | Nilai |
|---|---|
| Nama | `Pelanggan Demo` |
| Email | `pembeli.demo@pandawamotor.local` |
| Password | `Demo@123` |
| Nomor telepon | `081200000001` |

Pada halaman Login Pembeli dan Login Penjual tersedia tombol **Isi akun demo** untuk mengisi email dan password. Akun demo hanya untuk pengujian lokal. Hapus atau ganti kredensial tersebut sebelum aplikasi digunakan secara operasional. Pelanggan lain tetap dapat membuat akun melalui halaman registrasi. Akun Penjual memakai role `ADMIN` pada database dan merupakan satu-satunya akun pengelola toko. Aplikasi hanya menyediakan dua jenis akun: Pembeli dan Penjual.

## 8. Alur pelanggan dan transaksi

- Aplikasi dibuka pada Beranda publik dengan hero ringkas yang menampilkan mobil asli dari sampul Company Profile Pandawa Motor. Beranda menampilkan empat keunggulan, ringkasan layanan bengkel, serta pintasan ke katalog sparepart. Beranda tidak mengulang informasi kontak dan lokasi. Menu Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak masing-masing membuka halaman tersendiri, bukan berpindah ke bagian bawah satu halaman panjang. Halaman Kontak memuat nomor telepon, WhatsApp, email, Instagram, alamat, dan peta lokasi. Halaman Tentang Kami memuat pengenalan perusahaan, layanan, galeri kegiatan. Bagian Instansi & Perusahaan dihapus dari profil publik. Bagian data legalitas tidak ditampilkan pada profil publik.
- Tombol **Daftar / Login** membuka pilihan dua jenis akun: **Masuk sebagai Pembeli** atau **Masuk sebagai Penjual**. Registrasi hanya tersedia untuk akun pembeli.
- Pelanggan tidak mengisi alamat pengiriman. Aplikasi tidak menyediakan pengiriman atau kurir.
- Saat checkout, pelanggan memilih **Ambil sparepart saja** atau **Ambil sekaligus pasang di bengkel**.
- Jika pelanggan memilih pemasangan di bengkel, sistem menambahkan tarif pemasangan standar Rp150.000 secara otomatis apabila admin belum pernah mengatur tarif. Admin dapat mengubah nominal pada menu Layanan Bengkel. Sistem menyimpan biaya tersebut pada transaksi agar perubahan tarif berikutnya tidak mengubah pesanan lama.
- Metode pembayaran adalah **transfer Bank BJB** ke rekening **0014233911001 a.n. CV Pandawa Motor** atau **tunai langsung di bengkel**. Nomor rekening tidak ditampilkan pada beranda publik.
- Untuk transfer, pelanggan dapat mengunggah bukti pembayaran berupa JPG, JPEG, atau PNG dari menu Pesanan Saya. Sistem menyimpan file di folder data permanen `PandawaMotorData/uploads/payment-proofs` pada direktori pengguna, bukan di folder build/source. Lokasi dapat diubah melalui environment variable `PANDAWA_DATA_DIR`. Sistem mengubah status menjadi MENUNGGU VERIFIKASI. Admin memeriksa bukti dan mutasi bank sebelum menetapkan LUNAS. Unggah bukti tidak otomatis menyatakan pembayaran lunas.
- Untuk pembayaran tunai, status tetap BELUM DIBAYAR sampai admin mengonfirmasi penerimaan uang. Aplikasi belum terhubung ke API perbankan atau payment gateway.

## 9. Fitur admin

- Dashboard statistik produk, pelanggan, pesanan, booking, pendapatan lunas, dan stok rendah. Grafik penjualan menampilkan skala rupiah yang proporsional. Klik batang bulan untuk membuka daftar transaksi lunas pada bulan tersebut.
- Tambah, edit, dan aktifkan atau nonaktifkan produk.
- Cari produk berdasarkan kode, nama, kategori, dan deskripsi.
- Filter produk berdasarkan kategori dan status.
- Kelola kategori produk melalui form produk.
- Upload gambar produk ke folder `uploads/`.
- Tambah, edit, dan aktifkan atau nonaktifkan layanan bengkel. Admin dapat mengetik estimasi harga jasa secara langsung melalui tombol **Edit estimasi**. Jika belum ada tarif, pilih opsi **Belum ada estimasi harga, perlu konfirmasi bengkel**. Tarif jasa layanan terpisah dari tarif pasang sparepart.
- Cari dan filter layanan berdasarkan nama, deskripsi, dan status.
- Lihat ringkasan jumlah layanan aktif dan nonaktif serta detail deskripsi layanan.
- Cari dan filter pesanan berdasarkan status, lihat bukti transfer, pulihkan tautan bukti yang berpindah lokasi melalui tombol `Pulihkan bukti`, lalu perbarui status pesanan dan pembayaran. Pemulihan hanya menghubungkan ulang file dan tidak mengubah status pembayaran. Status pembayaran mencakup BELUM DIBAYAR, MENUNGGU VERIFIKASI, dan LUNAS.
- Atur tarif jasa pemasangan sparepart melalui tombol **Tarif pasang sparepart** pada halaman Layanan Bengkel. Admin dapat mengetik nominal langsung. Sistem menambahkan tarif ini ke total checkout ketika pelanggan memilih opsi ambil sekaligus pasang. Tarif ini tidak mengubah estimasi harga Balancing, Spooring, Tune Up, atau Booking Servis.
- Cari booking, filter status, lihat keluhan pelanggan, dan perbarui status booking.
- Lihat data pelanggan.
- Pantau ringkasan stok aktif, stok rendah, stok habis, dan riwayat pergerakan stok.
- Cari produk pada halaman monitoring stok dan tampilkan produk dengan stok rendah.
- Perbarui jumlah akhir stok langsung dari halaman Stok Barang. Sistem mencatat setiap penambahan atau pengurangan stok ke riwayat pergerakan.
- Lihat profil perusahaan dan ubah password admin.

## 10. Fitur pelanggan

- Registrasi dan login.
- Dashboard pembeli bergaya storefront dengan hero foto bengkel, pencarian cepat, ringkasan keranjang/pesanan/booking, pintasan kategori, kartu rekomendasi sparepart, informasi pengambilan/pembayaran/pemasangan, serta ringkasan aktivitas akun.
- Header akun pembeli menjaga rasio logo Pandawa Motor agar tidak terdistorsi. Kartu produk memakai foto sparepart demo lokal, tombol Detail, dan tombol tambah keranjang. Mini-cart menampilkan item, jumlah, subtotal, tombol Lihat Keranjang, dan Checkout.
- Riwayat pesanan menampilkan opsi pengambilan, biaya pemasangan, metode pembayaran, status pesanan, status pembayaran, serta status bukti transfer. Pelanggan dapat mengunggah dan melihat bukti transfer.
- Katalog sparepart dengan pencarian langsung, filter kategori, jumlah hasil, dan detail produk. Grid produk menyesuaikan jumlah hasil filter sehingga tidak meninggalkan panel kosong memanjang.
- Keranjang dengan badge jumlah item, animasi singkat saat produk ditambahkan, mini-cart, pilihan Lihat Keranjang, dan Checkout langsung.
- Pilihan pembayaran transfer Bank BJB atau tunai di bengkel.
- Pilihan pengambilan sparepart saja atau pengambilan sekaligus pemasangan di bengkel.
- Riwayat pesanan dan status transaksi.
- Katalog layanan bengkel.
- Booking servis dengan data kendaraan, tanggal, waktu, dan keluhan.
- Riwayat booking dan statusnya.
- Profil akun dan ubah password.

## 11. Aturan transaksi

- Checkout membuat pesanan berstatus `MENUNGGU KONFIRMASI`.
- Metode pembayaran baru yang tersedia adalah `TRANSFER BANK BJB` dan `TUNAI DI BENGKEL`. Data historis dengan metode lama tidak diubah.
- Pembayaran awal berstatus `BELUM DIBAYAR`. Unggah bukti transfer mengubah status menjadi `MENUNGGU VERIFIKASI`, bukan LUNAS. Admin menetapkan `LUNAS` setelah memeriksa mutasi bank atau menerima pembayaran tunai.
- Biaya pemasangan tersimpan pada pesanan dan masuk ke total transaksi jika pelanggan memilih ambil sekaligus pasang.
- Aplikasi mengurangi stok melalui transaksi database saat checkout.
- Jika admin membatalkan pesanan, aplikasi mengembalikan stok satu kali.
- Pesanan yang sudah dibatalkan atau selesai tidak dapat diaktifkan kembali.
- Admin mengubah pembayaran menjadi `LUNAS` setelah memeriksa bukti/mutasi transfer atau menerima pembayaran tunai.
- Admin hanya dapat menyelesaikan pesanan jika pembayaran berstatus `LUNAS`.
- Jadwal booking merupakan permintaan pelanggan dan menunggu konfirmasi admin.

## 12. Data dan aset

Harga dan stok produk awal berasal dari data simulasi prototype. Nilai tersebut bukan daftar harga resmi Pandawa Motor. Company profile tidak mencantumkan tarif layanan, sehingga harga layanan awal dibiarkan kosong dan admin dapat mengisinya setelah memperoleh data resmi.

Foto utama Beranda memakai mobil putih asli dari sampul Company Profile Pandawa Motor. Aplikasi mengambil gambar kendaraan dan soft mask transparansi langsung dari PDF, lalu menggabungkannya menjadi aset PNG. Foto galeri kegiatan memakai dokumentasi yang tersedia di Company Profile. Bagian Instansi & Perusahaan serta seluruh strip logo organisasi sudah dihapus dari halaman Tentang Kami. Katalog menggunakan foto demo sparepart otomotif sebagai ilustrasi produk dummy. Foto katalog bukan foto stok aktual. Admin dapat menggantinya dengan foto produk aktual melalui form produk. Jika database belum tersedia atau belum berisi produk aktif, katalog menampilkan delapan produk demo. Harga dan stok demo hanya untuk presentasi, tidak disimpan ke database.

## 13. Struktur kode

```text
src/main/java/id/pandawamotor/
├── Main.java
├── AppContext.java
├── config/
├── dao/
├── model/
├── service/
├── ui/
└── util/
```

- `model`: representasi data.
- `dao`: query dan akses database.
- `service`: aturan bisnis dan validasi.
- `ui`: halaman dan komponen Swing.
- `config`: konfigurasi dan koneksi database.
- `util`: hashing password dan format data.

## 14. Batasan versi awal

- Aplikasi ini merupakan desktop application. Admin dan pelanggan menjalankan aplikasi desktop yang sama dengan hak akses berbeda.
- Beranda, Katalog Sparepart, Layanan Bengkel, Tentang Kami, dan Kontak merupakan tampilan terpisah di dalam aplikasi desktop. Halaman Kontak memuat pratinjau peta OpenStreetMap yang mengambil tile peta saat aplikasi terhubung ke internet. Jika koneksi tidak tersedia, aplikasi menampilkan pratinjau peta sederhana dan tetap menyediakan tombol untuk membuka Google Maps. Belum tersedia website terpisah, aplikasi Android/iOS, API perbankan, payment gateway, integrasi kurir, atau notifikasi WhatsApp otomatis. Bukti transfer dikirim pelanggan melalui WhatsApp dan diverifikasi manual oleh admin.
- Konfirmasi booking masih manual oleh admin. Sistem belum menghitung kapasitas berdasarkan jumlah stall atau mekanik.
- Project perlu koneksi MySQL aktif dan dependency Maven agar fungsi database dapat berjalan.

## 15. Status verifikasi

Source Java telah lolos pemeriksaan sintaks dengan target `javac --release 17` menggunakan stub compile-time untuk BCrypt. Pemeriksaan ini bukan pengganti build Maven dengan dependency asli. Build Maven, GUI runtime terbaru, dan integrasi MySQL belum dapat diuji pada lingkungan pembuatan karena Apache Maven dan server MySQL tidak tersedia. Ikuti langkah pada `docs/VERIFICATION.md` untuk menyelesaikan pengujian setelah project dibuka di komputer lokal.


### Navigasi dan pengalaman akun

- Beranda publik menyediakan satu tombol **Daftar / Login**. Pengunjung memilih masuk sebagai **Pembeli** atau **Penjual**.
- Pembeli menggunakan top navigation bergaya storefront, halaman beranda belanja, katalog foto sparepart demo, badge keranjang, mini-cart, dan tombol checkout langsung.
- Penjual menggunakan dashboard pengelolaan dengan sidebar berukuran tetap dan logo yang tidak meregang.
- Footer kontak berada di akhir konten yang dapat digulir, bukan menempel di bawah jendela.
- Beranda publik hanya menampilkan pilihan umum **Transfer** dan **Tunai di Bengkel**. Nomor rekening hanya tampil pada checkout setelah pembeli masuk.


## Penyempurnaan UI terbaru

Paket ini menyertakan perbaikan responsivitas layout, pemetaan foto katalog, aset foto sparepart demo HD, ikon trolley, dialog pilihan akun, mini-cart, serta dashboard Penjual dengan grafik pendapatan enam bulan. Dashboard Pembeli difokuskan pada belanja dan aktivitas akun. Preview hasil uji visual tersedia di `docs/previews`.

Catatan: uji visual memakai data simulasi. Pengujian transaksi dan laporan terhadap MySQL harus dilakukan setelah konfigurasi database lokal aktif.

## 10. Pembaruan antarmuka terbaru

Revisi antarmuka terbaru memperbesar tipografi pada Beranda, katalog Sparepart, Layanan Bengkel, Kontak, dan Tentang Kami agar lebih mudah dibaca pada resolusi 1024 × 768 maupun desktop yang lebih besar.

Halaman Tentang Kami kini menampilkan:
- Pengenalan singkat PT. Pandawa Motor Kemakmuran.
- Informasi tahun berdiri dan pendiri.
- Dua kelompok layanan: Vehicle Service dan Spare-Part.
- Galeri lima foto kegiatan bengkel.

Galeri menggunakan mode gambar utuh (contain), sehingga foto tidak terpotong. Bagian logo instansi/klien dan data legalitas tidak ditampilkan. Beranda tetap menggunakan ilustrasi mobil putih yang diambil dari sampul Company Profile.

Preview UI terbaru berada di `docs/previews/`:
- `beranda-final-v9-1024.png` dan `beranda-final-v9-1600.png`
- `sparepart-final-v9-1024.png`
- `layanan-final-v9-1024.png`
- `profil-final-v9-1024.png` dan `profil-final-v9-1600.png`
- `kontak-final-v9-1024.png`

Pemeriksaan kompilasi Java 17 untuk 26 file source berhasil. Preview halaman publik diuji melalui GUI pada resolusi 1024 × 768 dan 1600 × 1000. Build Maven dan koneksi MySQL tetap perlu diuji pada komputer pengguna.

## 11. Revisi UI tindak lanjut

Pembaruan tindak lanjut ini fokus pada koreksi elemen yang masih terpotong pada halaman publik.

Perbaikan utama:
- Subtitle logo header tidak lagi terpotong.
- Kartu manfaat di Beranda dirapikan agar judul dan deskripsi tidak turun berantakan.
- Tombol **Jelajahi Sparepart** tidak lagi terpotong.
- Kartu produk Sparepart ditinggikan agar harga, stok, dan tombol tampil utuh.
- Tombol keranjang memakai ikon troli vektor animatif, bukan simbol karakter.
- Daftar layanan memakai bullet ikon yang rapi, bukan simbol font yang tidak konsisten.
- Galeri Tentang Kami diganti menjadi tiga foto yang lebih besar dan tidak menampilkan plat nomor kendaraan.

Preview terbaru:
- `docs/previews/beranda-final-v11-1024.png`
- `docs/previews/sparepart-final-v10-1024.png`
- `docs/previews/layanan-final-v10-1024.png`
- `docs/previews/profil-final-v10-1024.png`

## 12. Penyempurnaan akhir area Beranda

Pembaruan ini menyelesaikan dua bagian yang masih terpotong pada area Beranda:
- Panel katalog sparepart mendapat ruang vertikal tambahan. Deskripsi sekarang membungkus teks dengan tinggi yang cukup sehingga kalimat tampil utuh.
- Panel Layanan Bengkel mendapat tinggi yang cukup untuk menampilkan seluruh daftar layanan dan tombol Booking Servis.
- Tinggi area dua kolom disesuaikan agar kedua panel tetap sejajar dan tidak memotong komponen di bagian bawah.

Preview validasi terbaru:
- `docs/previews/beranda-final-v12-1800.png`
- `docs/previews/beranda-final-v12-1280.png`


## 16. Revisi v15

- Tabel Booking Servis, Pesanan, dan Layanan Bengkel mempertahankan lebar kolom yang memadai. Aplikasi menampilkan scroll horizontal jika seluruh kolom tidak muat pada lebar jendela. Tinggi baris menyesuaikan isi teks agar keterangan panjang tidak terpotong.
- Tabel layanan memakai renderer teks multiline yang menghitung tinggi baris berdasarkan lebar kolom.
- Foto bukti transfer baru tersimpan di direktori data permanen pada folder pengguna. Untuk mengubah lokasi penyimpanan, atur environment variable `PANDAWA_DATA_DIR` sebelum aplikasi dijalankan.
- Path bukti lama tetap dicari pada direktori kerja dan lokasi aplikasi. Jika file lama memang sudah tidak ada, admin dapat memilih file aslinya melalui tombol `Pulihkan bukti`. Pemulihan tidak mengubah status pesanan atau pembayaran. Jika file asli telah terhapus, pelanggan perlu mengunggah ulang bukti.
- Perbaikan `Generated keys not requested` pada proses penyimpanan kategori produk. Form produk juga memvalidasi panjang kode, nama, kategori, harga, dan stok sebelum menyimpan. Input nominal mendukung format `55000` maupun `55.000`.
- Pemeriksaan kompilasi seluruh source Java dengan `javac --release 17` berhasil. Build Maven dan integrasi MySQL tetap perlu diuji pada komputer pengguna karena Maven dan server MySQL tidak tersedia pada lingkungan pembuatan.

## v17
- Jam dan tanggal WIB real-time pada header storefront publik, sebelum login.
- Timer berhenti saat jendela disembunyikan atau ditutup.
- Pengaturan operasional dan database v16 tidak diubah.
