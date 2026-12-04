# SISTEM PENJUALAN TIKET KONSER — KONSERKU
### Aplikasi Java Swing + JDBC + MySQL

## 1. Identitas Kelompok

**Kelompok:** 3

**Judul Tema:** Sistem Penjualan Tiket Konser dan Event (KonserKu)

**Mata Kuliah:** Pemrograman Berorientasi Objek

**Anggota Kelompok:**

1. **Anfa' Annas**
   - NPM: 2510631250024

2. **Dillan Gustav Alvaro**
   - NPM: 2510631250030

3. **Fathih Askar Mubina**
   - NPM: 2510631250024

## 2. Deskripsi Aplikasi

**KonserKu** merupakan aplikasi desktop berbasis Java yang dirancang untuk mempermudah proses pengelolaan dan penjualan tiket konser maupun event. Aplikasi ini menyediakan dua jenis hak akses, yaitu Admin dan Pembeli.

Admin dapat mengelola data event, kategori tiket, zona dan kursi, serta melihat laporan penjualan. Sementara itu, Pembeli dapat melihat daftar konser, memilih tiket dan kursi, melakukan pembelian, serta melihat riwayat transaksi dan E-Ticket yang dilengkapi QR Code.

Aplikasi ini dikembangkan menggunakan Java Swing sebagai antarmuka pengguna, Java Collection Framework untuk pengelolaan data di memori, serta JDBC dan MySQL sebagai sistem penyimpanan data.

**Fitur Utama:**
- Login dan registrasi akun.
- Dashboard Admin dan Pembeli.
- Pengelolaan data konser dan event (CRUD).
- Pengelolaan kategori tiket, harga, dan stok.
- Pengelolaan zona dan kursi.
- Pembelian tiket dan pemilihan kursi.
- E-Ticket dengan QR Code yang dapat disimpan sebagai PNG.
- Riwayat transaksi pembelian.
- Laporan penjualan dan pendapatan.
- Spotlight banner dan filter daftar konser.

## 3. Kebutuhan Sistem

Berikut perangkat lunak yang dibutuhkan untuk menjalankan aplikasi KonserKu:

- **Sistem Operasi:** Windows 10/11 atau Linux.
- **Bahasa Pemrograman:** Java.
- **JDK:** JDK 11 atau lebih baru.
- **IDE:** Visual Studio Code.
- **Ekstensi IDE:** Extension Pack for Java.
- **DBMS:** MySQL 5.7+ atau MariaDB 10.3+.
- **Database Connector:** MySQL Connector/J.
- **GUI:** Java Swing.
- **Sistem Database:** JDBC.
- **Pengelolaan Database:** phpMyAdmin (opsional).

**Catatan:** Aplikasi tetap dapat dijalankan menggunakan mode memori apabila database MySQL atau JDBC belum tersedia. Namun, penyimpanan data secara permanen membutuhkan koneksi database.

## 4. Akun Demo

Gunakan akun berikut untuk mencoba aplikasi:

**Admin**
- Email: `admin@konserku.id`
- Password: `admin123`

**Pembeli**
- Email: `demo@konserku.id`
- Password: `demo123`

## 5. Cara Menjalankan Aplikasi

### A. Persiapan

1. Install JDK 11 atau versi yang lebih baru.
2. Install Visual Studio Code.
3. Install ekstensi **Extension Pack for Java**.
4. Pastikan Java sudah terpasang dengan memeriksa perintah berikut di terminal:

```bash
java -version
javac -version
```

### B. Konfigurasi Database

1. Jalankan MySQL melalui XAMPP atau aplikasi database lainnya.
2. Buka phpMyAdmin.
3. Import file database:

```text
database/db_penjualan_tiket.sql
```

Alternatif menggunakan terminal:

```bash
mysql -u root -p < database/db_penjualan_tiket.sql
```

4. Letakkan file `mysql-connector-j-*.jar` di dalam folder `lib/`.
5. Sesuaikan konfigurasi URL, username, dan password database pada:

```text
src/database/Koneksi.java
```

### C. Menjalankan Program

1. Buka folder project KonserKu melalui Visual Studio Code.
2. Buka file `src/Main.java`.
3. Klik tombol **Run** untuk menjalankan program.

Alternatif menjalankan aplikasi melalui file:

```text
jalankan.bat
```

atau:

```bash
./jalankan.sh
```

4. Setelah aplikasi terbuka, lakukan login menggunakan akun demo yang tersedia.

**Informasi Mode Aplikasi:**

- **Mode Database MySQL:** Aplikasi terhubung dengan database dan dapat menyimpan perubahan secara permanen.
- **Mode Memori:** Aplikasi menggunakan data sementara di dalam memori apabila database atau driver JDBC tidak tersedia.

## 6. Arsitektur Aplikasi

Aplikasi KonserKu menggunakan beberapa layer dengan pembagian tugas sebagai berikut:

**1. View (Paket `gui`)**

Berfungsi sebagai antarmuka pengguna menggunakan Java Swing, meliputi Login, Dashboard, Event, Tiket, ZonaSeat, Pembelian, Riwayat, dan Laporan.

**2. Controller/Service (Paket `service`)**

Berfungsi menangani validasi dan aturan bisnis serta mengkoordinasikan pengelolaan koleksi dan database.

**3. Model (Paket `model`)**

Berisi representasi objek dan entitas aplikasi, seperti User, Event, Zona, Seat, Transaksi, dan Tiket. Kelas `Tiket` menggunakan konsep abstract class yang diturunkan menjadi `TiketVIP`, `TiketFestival`, dan `TiketEarlyBird`.

**4. Memory (Paket `collection`)**

Berfungsi mengelola data sementara menggunakan Java Collection Framework, seperti ArrayList dan HashMap.

**5. Database (Paket `database`)**

Berfungsi menghubungkan aplikasi dengan MySQL menggunakan JDBC dan DAO untuk menjalankan operasi database.

**Alur Pengelolaan Data:**

Saat aplikasi dijalankan, data dari database dimuat ke dalam koleksi di memori. Ketika terdapat perubahan data, proses dilakukan melalui service, kemudian DAO menyimpan perubahan ke database sebelum koleksi di memori diperbarui.

## 7. Penerapan Konsep Pemrograman Berorientasi Objek (PBO)

Aplikasi KonserKu menerapkan empat konsep utama PBO:

**1. Encapsulation**

Menggunakan atribut dengan hak akses `private` serta method getter dan setter untuk mengatur akses data.

**2. Inheritance**

Kelas `TiketVIP`, `TiketFestival`, dan `TiketEarlyBird` mewarisi kelas abstrak `Tiket`.

**3. Polymorphism**

Method yang diwariskan dapat memiliki implementasi berbeda pada setiap jenis tiket.

**4. Abstraction**

Kelas abstrak `Tiket` digunakan sebagai dasar pembentukan berbagai jenis tiket.

## 8. Struktur Folder Project

```text
SistemPenjualanTiket/
│
├── src/
│   ├── model/
│   ├── gui/
│   ├── service/
│   ├── collection/
│   ├── database/
│   └── Main.java
│
├── database/
│   └── db_penjualan_tiket.sql
│
├── lib/
│   └── mysql-connector-j-*.jar
│
├── gambar/
│   ├── poster/
│   └── spotlight/
│
├── dokumentasi/
│   └── screenshot/
│
├── jalankan.bat
├── jalankan.sh
└── README.md
```

## 9. Peta Implementasi Tugas

**P10 — Collection Framework**
- `src/collection/DataKoleksi.java`
- `src/collection/DataSeat.java`
- `src/collection/DataEvent.java`

**P11 — GUI Layout**
- `src/gui/PembelianFrame.java`
- `src/gui/DashboardFrame.java`

**P12 — Event Handling**
- `src/gui/EventFrame.java`
- `src/gui/PembelianFrame.java`
- `src/gui/LoginFrame.java`

**P13 — JDBC**
- `src/database/Koneksi.java`
- `src/database/EventDAO.java`
- `src/database/TransaksiDAO.java`

Skema database tersedia pada `database/db_penjualan_tiket.sql`.

Dokumentasi tampilan aplikasi tersedia pada folder `dokumentasi/screenshot/`.

## 10. Catatan Tambahan

### A. Data Konser dan Gambar

- Terdapat 17 data konser contoh yang tersedia pada database dan `DataAwal.java`.
- Gambar poster konser disimpan pada folder `gambar/poster/`.
- Gambar banner Spotlight disimpan pada folder `gambar/spotlight/`.
- Nama file gambar disimpan pada kolom `poster` dan `spotlight` dalam tabel `event`.
- Folder `gambar/` harus tetap berada di dalam folder utama project.

### B. Spotlight

Fitur Spotlight menampilkan banner konser secara otomatis setiap 4,5 detik dengan animasi perpindahan yang halus. Pengguna dapat menggunakan tombol navigasi, indikator titik, maupun klik banner untuk membuka event.

### C. E-Ticket dan QR Code

Setelah pembelian berhasil, pengguna dapat melihat E-Ticket yang dilengkapi QR Code. E-Ticket juga dapat disimpan dalam format PNG.

### D. Filter Konser

Halaman depan pembeli menyediakan filter:

- Semua
- Highlights
- Trending
- Latest

Label event dapat diatur oleh Admin melalui halaman Kelola Event.

### E. Aturan Pembelian Tiket

Setiap jenis tiket memiliki batas maksimal pembelian per transaksi:

- VIP: maksimal 6 tiket.
- Festival: maksimal 10 tiket.
- Early Bird: maksimal 4 tiket.

### F. Catatan Database

Apabila menggunakan database versi lama, lakukan import ulang file `database/db_penjualan_tiket.sql` agar struktur tabel `event` memiliki kolom tambahan:

- `tanggal_selesai`
- `poster`
- `spotlight`
- `label`

---

**KonserKu — Sistem Penjualan Tiket Konser dan Event**

Dikembangkan oleh Kelompok 3 sebagai proyek pembelajaran Pemrograman Berorientasi Objek menggunakan Java Swing, Java Collection Framework, JDBC, dan MySQL.