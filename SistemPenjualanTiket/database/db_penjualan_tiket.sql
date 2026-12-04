-- =====================================================================
--  Database  : db_penjualan_tiket  (MySQL 5.7+ / MariaDB 10.3+)
--  Aplikasi  : Sistem Penjualan Tiket Konser "KonserKu"
--  Cara pakai: import file ini lewat phpMyAdmin (tab Import) atau:
--              mysql -u root -p < db_penjualan_tiket.sql
-- =====================================================================
DROP DATABASE IF EXISTS db_penjualan_tiket;
CREATE DATABASE db_penjualan_tiket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_penjualan_tiket;

-- ---------- TABEL ----------
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,              -- SHA-256 hex
    role          ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB;

CREATE TABLE event (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nama      VARCHAR(150) NOT NULL,
    tanggal   DATETIME     NOT NULL,
    lokasi    VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    status    ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    tanggal_selesai DATETIME NULL,                    -- untuk konser lebih dari 1 hari (boleh kosong)
    poster    VARCHAR(100) NULL,                      -- nama file di folder gambar/poster (tanpa .jpg)
    spotlight VARCHAR(100) NULL,                      -- nama file di folder gambar/spotlight (kosong = tidak tampil di Spotlight)
    label     ENUM('HIGHLIGHTS','TRENDING','LATEST') NOT NULL DEFAULT 'LATEST'
) ENGINE=InnoDB;

CREATE TABLE zona (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    nama     VARCHAR(50) NOT NULL,
    tipe     ENUM('NUMBERED','FREE_SEATING') NOT NULL,
    CONSTRAINT fk_zona_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tiket (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    zona_id  INT NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    jenis    ENUM('VIP','FESTIVAL','EARLY_BIRD') NOT NULL,
    harga    DECIMAL(12,2) NOT NULL CHECK (harga >= 0),
    stok     INT NOT NULL CHECK (stok >= 0),
    CONSTRAINT fk_tiket_zona FOREIGN KEY (zona_id) REFERENCES zona(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE seat (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    zona_id INT NOT NULL,
    nomor   VARCHAR(10) NOT NULL,
    status  ENUM('AVAILABLE','SOLD') NOT NULL DEFAULT 'AVAILABLE',
    UNIQUE KEY uq_seat (zona_id, nomor),
    CONSTRAINT fk_seat_zona FOREIGN KEY (zona_id) REFERENCES zona(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE transaksi (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    tanggal DATETIME NOT NULL,
    total   DECIMAL(14,2) NOT NULL,
    status  ENUM('BERHASIL','DIBATALKAN') NOT NULL DEFAULT 'BERHASIL',
    CONSTRAINT fk_trx_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE detail_transaksi (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    transaksi_id INT NOT NULL,
    tiket_id     INT NOT NULL,
    event_id     INT NOT NULL,
    qty          INT NOT NULL CHECK (qty > 0),
    harga_satuan DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_det_trx   FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,
    CONSTRAINT fk_det_tiket FOREIGN KEY (tiket_id)     REFERENCES tiket(id),
    CONSTRAINT fk_det_event FOREIGN KEY (event_id)     REFERENCES event(id)
) ENGINE=InnoDB;

CREATE TABLE detail_seat (
    detail_id INT NOT NULL,
    seat_id   INT NOT NULL,
    PRIMARY KEY (detail_id, seat_id),
    CONSTRAINT fk_ds_detail FOREIGN KEY (detail_id) REFERENCES detail_transaksi(id) ON DELETE CASCADE,
    CONSTRAINT fk_ds_seat   FOREIGN KEY (seat_id)   REFERENCES seat(id)
) ENGINE=InnoDB;

-- ---------- DATA AWAL ----------
-- Akun demo: admin@konserku.id / admin123  |  demo@konserku.id / demo123
INSERT INTO users (id, nama, email, password_hash, role) VALUES
(1, 'Admin KonserKu', 'admin@konserku.id', SHA2('admin123', 256), 'ADMIN'),
(2, 'Demo Pembeli',   'demo@konserku.id',  SHA2('demo123', 256),  'USER');

INSERT INTO event (id, nama, tanggal, lokasi, deskripsi, status, tanggal_selesai, poster, spotlight, label) VALUES
(1, 'Guns N'' Roses World Tour', '2026-11-21 19:00:00', 'Jakarta', 'Band hard rock legendaris membawakan hits klasik mereka dalam satu malam penuh energi.', 'AKTIF', NULL, 'guns-n-roses', NULL, 'HIGHLIGHTS'),
(2, 'Soundrenaline: Sana Sini', '2026-11-21 15:30:00', 'Bandung', 'Festival musik lintas genre dengan deretan penampil dari berbagai skena.', 'AKTIF', NULL, 'soundrenaline', NULL, 'LATEST'),
(3, 'Lomba Sihir: Konser Ujung Dunia', '2026-11-21 19:00:00', 'Jakarta', 'Konser Lomba Sihir, perayaan lagu-lagu mereka bersama para penonton setia.', 'AKTIF', NULL, 'lomba-sihir', 'lomba-sihir', 'LATEST'),
(4, 'My Chemical Romance', '2026-11-22 19:30:00', 'Jakarta', 'Band rock alternatif asal Amerika Serikat tampil membawakan lagu-lagu andalannya.', 'AKTIF', NULL, 'mcr', 'mcr', 'TRENDING'),
(5, 'Rony Parulian Showcase', '2026-11-24 20:00:00', 'Jakarta', 'Showcase intim Rony Parulian dengan penampilan langsung dan suasana hangat.', 'AKTIF', NULL, 'parulian', NULL, 'LATEST'),
(6, 'The Jesus and Mary Chain', '2026-11-27 20:00:00', 'Jakarta', 'Band alternatif rock asal Skotlandia dengan suara khas penuh feedback gitar.', 'AKTIF', NULL, 'jamc', 'jamc', 'TRENDING'),
(7, 'Simple Plan Tour', '2026-11-27 19:30:00', 'Jakarta', 'Band pop punk asal Kanada kembali menyapa penggemar Indonesia lewat tur mereka.', 'AKTIF', NULL, 'simple-plan', 'simple-plan', 'TRENDING'),
(8, 'Simple Plan Tour', '2026-11-28 19:30:00', 'Surabaya', 'Band pop punk asal Kanada tampil di Surabaya dalam rangkaian tur Indonesia.', 'AKTIF', NULL, 'simple-plan', NULL, 'LATEST'),
(9, 'Kings of Convenience Asia Tour', '2026-11-28 19:30:00', 'Jakarta', 'Duo asal Norwegia dengan harmoni akustik yang tenang, tampil dua malam di Jakarta.', 'AKTIF', '2026-11-29 22:00:00', 'kings-of-convenience', 'kings-of-convenience', 'HIGHLIGHTS'),
(10, 'Joyland Sessions', '2026-11-28 15:00:00', 'Jakarta', 'Rangkaian sesi musik Joyland dengan lineup lintas negara dalam satu hari.', 'AKTIF', NULL, 'joyland', 'joyland', 'LATEST'),
(11, 'BOYNEXTDOOR Tour KNOCK ON Vol.2', '2026-12-05 18:00:00', 'Tangerang', 'Boy group asal Korea Selatan menggelar konser tur KNOCK ON Vol.2.', 'AKTIF', NULL, 'boynextdoor', NULL, 'TRENDING'),
(12, '5 Seconds of Summer', '2026-12-06 19:30:00', 'Jakarta', 'Band pop rock asal Australia hadir dengan penampilan live penuh energi.', 'AKTIF', NULL, '5sos', NULL, 'TRENDING'),
(13, 'Boyz II Men + Dewa19', '2026-12-09 19:30:00', 'Jakarta', 'Kolaborasi malam musik antara grup vokal R&B Boyz II Men dan band Indonesia Dewa 19.', 'AKTIF', NULL, 'boyz2men-dewa19', 'boyz2men-dewa19', 'HIGHLIGHTS'),
(14, 'Djakarta Warehouse Project', '2026-12-11 16:00:00', 'Jakarta', 'Festival musik elektronik tahunan selama tiga hari dengan panggung megah.', 'AKTIF', '2026-12-13 23:59:00', 'dwp', NULL, 'HIGHLIGHTS'),
(15, 'KAVANA: Second Act Asia Tour', '2026-12-12 20:00:00', 'Jakarta', 'Penyanyi KAVANA membawakan tur Second Act Asia dengan suasana R&B yang intim.', 'AKTIF', NULL, 'kavana', NULL, 'LATEST'),
(16, 'JKT48 15th Anniversary Concert', '2026-12-19 15:00:00', 'Surabaya', 'Konser perayaan 15 tahun JKT48 bersama para member dan penggemar.', 'AKTIF', NULL, 'jkt48', NULL, 'TRENDING'),
(17, 'BTS World Tour ARIRANG', '2026-12-26 19:00:00', 'Jakarta', 'Grup K-pop BTS menggelar tur dunia ARIRANG dengan beberapa hari pertunjukan di Jakarta.', 'AKTIF', '2026-12-29 22:00:00', 'bts', 'bts', 'HIGHLIGHTS');

INSERT INTO zona (id, event_id, nama, tipe) VALUES
(1, 1, 'VIP', 'NUMBERED'),
(2, 1, 'Festival', 'FREE_SEATING'),
(3, 2, 'Festival', 'FREE_SEATING'),
(4, 3, 'VIP', 'NUMBERED'),
(5, 3, 'Festival', 'FREE_SEATING'),
(6, 4, 'VIP', 'NUMBERED'),
(7, 4, 'Festival', 'FREE_SEATING'),
(8, 5, 'VIP', 'NUMBERED'),
(9, 5, 'Festival', 'FREE_SEATING'),
(10, 6, 'VIP', 'NUMBERED'),
(11, 6, 'Festival', 'FREE_SEATING'),
(12, 7, 'VIP', 'NUMBERED'),
(13, 7, 'Festival', 'FREE_SEATING'),
(14, 8, 'VIP', 'NUMBERED'),
(15, 8, 'Festival', 'FREE_SEATING'),
(16, 9, 'VIP', 'NUMBERED'),
(17, 9, 'Festival', 'FREE_SEATING'),
(18, 10, 'VIP', 'NUMBERED'),
(19, 10, 'Festival', 'FREE_SEATING'),
(20, 11, 'VIP', 'NUMBERED'),
(21, 11, 'Festival', 'FREE_SEATING'),
(22, 12, 'VIP', 'NUMBERED'),
(23, 12, 'Festival', 'FREE_SEATING'),
(24, 13, 'VIP', 'NUMBERED'),
(25, 13, 'Festival', 'FREE_SEATING'),
(26, 14, 'VIP', 'NUMBERED'),
(27, 14, 'Festival', 'FREE_SEATING'),
(28, 15, 'VIP', 'NUMBERED'),
(29, 15, 'Festival', 'FREE_SEATING'),
(30, 16, 'VIP', 'NUMBERED'),
(31, 16, 'Festival', 'FREE_SEATING'),
(32, 17, 'VIP', 'NUMBERED'),
(33, 17, 'Festival', 'FREE_SEATING');

INSERT INTO tiket (id, zona_id, kategori, jenis, harga, stok) VALUES
(1, 1, 'Rock', 'VIP', 3500000, 24),
(2, 2, 'Rock', 'FESTIVAL', 1800000, 150),
(3, 2, 'Rock', 'EARLY_BIRD', 1500000, 60),

(4, 3, 'Rock', 'FESTIVAL', 350000, 150),
(5, 3, 'Rock', 'EARLY_BIRD', 275000, 60),

(6, 4, 'Indie', 'VIP', 650000, 24),
(7, 5, 'Indie', 'FESTIVAL', 400000, 150),

(8, 6, 'Alternative', 'VIP', 3200000, 24),
(9, 7, 'Alternative', 'FESTIVAL', 1650000, 150),
(10, 7, 'Alternative', 'EARLY_BIRD', 1400000, 60),

(11, 8, 'Pop', 'VIP', 450000, 24),
(12, 9, 'Pop', 'FESTIVAL', 250000, 150),

(13, 10, 'Alternative', 'VIP', 1500000, 24),
(14, 11, 'Alternative', 'FESTIVAL', 950000, 150),
(15, 11, 'Alternative', 'EARLY_BIRD', 800000, 60),

(16, 12, 'Pop Punk', 'VIP', 1700000, 24),
(17, 13, 'Pop Punk', 'FESTIVAL', 950000, 150),
(18, 13, 'Pop Punk', 'EARLY_BIRD', 800000, 60),

(19, 14, 'Pop Punk', 'VIP', 1500000, 24),
(20, 15, 'Pop Punk', 'FESTIVAL', 850000, 150),

(21, 16, 'Folk', 'VIP', 2200000, 24),
(22, 17, 'Folk', 'FESTIVAL', 1250000, 150),
(23, 17, 'Folk', 'EARLY_BIRD', 1050000, 60),

(24, 18, 'Indie', 'VIP', 1200000, 24),
(25, 19, 'Indie', 'FESTIVAL', 450000, 150),
(26, 19, 'Indie', 'EARLY_BIRD', 350000, 60),

(27, 20, 'K-Pop', 'VIP', 2800000, 24),
(28, 21, 'K-Pop', 'FESTIVAL', 1600000, 150),

(29, 22, 'Pop Rock', 'VIP', 3000000, 24),
(30, 23, 'Pop Rock', 'FESTIVAL', 1500000, 150),
(31, 23, 'Pop Rock', 'EARLY_BIRD', 1250000, 60),

(32, 24, 'R&B', 'VIP', 2900000, 24),
(33, 25, 'R&B', 'FESTIVAL', 1400000, 150),
(34, 25, 'R&B', 'EARLY_BIRD', 1100000, 60),

(35, 26, 'EDM', 'VIP', 2500000, 24),
(36, 27, 'EDM', 'FESTIVAL', 1300000, 150),
(37, 27, 'EDM', 'EARLY_BIRD', 1000000, 60),

(38, 28, 'R&B', 'VIP', 2400000, 24),
(39, 29, 'R&B', 'FESTIVAL', 1200000, 150),

(40, 30, 'J-Pop', 'VIP', 1200000, 24),
(41, 31, 'J-Pop', 'FESTIVAL', 600000, 150),
(42, 31, 'J-Pop', 'EARLY_BIRD', 450000, 60),

(43, 32, 'K-Pop', 'VIP', 6500000, 24),
(44, 33, 'K-Pop', 'FESTIVAL', 3200000, 150);

-- Kursi A01..A24 untuk setiap zona bertipe NUMBERED
INSERT INTO seat (zona_id, nomor, status)
SELECT z.id, CONCAT('A', LPAD(n.i, 2, '0')), 'AVAILABLE'
FROM zona z
JOIN (SELECT a.d + b.d * 10 + 1 AS i
      FROM (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
            UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a
      CROSS JOIN (SELECT 0 d UNION SELECT 1 UNION SELECT 2) b) n
  ON n.i <= 24
WHERE z.tipe = 'NUMBERED'
ORDER BY z.id, n.i;

-- ---------- CONTOH QUERY (untuk laporan / dokumentasi) ----------
-- Pendapatan per event:
-- SELECT e.nama, SUM(d.qty * d.harga_satuan) AS pendapatan
-- FROM detail_transaksi d JOIN transaksi t ON t.id = d.transaksi_id
-- JOIN event e ON e.id = d.event_id
-- WHERE t.status = 'BERHASIL' GROUP BY e.id;
