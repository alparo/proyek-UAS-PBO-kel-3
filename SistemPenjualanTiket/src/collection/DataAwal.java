package collection;

import java.time.LocalDateTime;
import model.*;
import service.AuthService;

/**
 * Data contoh (seed) yang dipakai saat database MySQL tidak tersedia
 * (mode memori). Isinya sama dengan database/db_penjualan_tiket.sql.
 */
public class DataAwal {
    public static void isi() {
        DataUser users = DataUser.getInstance();
        DataEvent events = DataEvent.getInstance();
        DataZona zonas = DataZona.getInstance();
        DataTiket tikets = DataTiket.getInstance();

        users.tambah(new User(1, "Admin KonserKu", "admin@konserku.id", AuthService.hash("admin123"), User.Role.ADMIN));
        users.tambah(new User(2, "Demo Pembeli", "demo@konserku.id", AuthService.hash("demo123"), User.Role.USER));

        events.tambah(new Event(1, "Guns N' Roses World Tour", LocalDateTime.of(2026, 11, 21, 19, 0),
                "Jakarta", "Band hard rock legendaris membawakan hits klasik mereka dalam satu malam penuh energi.", Event.Status.AKTIF)
                .tampilan("guns-n-roses", null, Event.Label.HIGHLIGHTS, null));
        events.tambah(new Event(2, "Soundrenaline: Sana Sini", LocalDateTime.of(2026, 11, 21, 15, 30),
                "Bandung", "Festival musik lintas genre dengan deretan penampil dari berbagai skena.", Event.Status.AKTIF)
                .tampilan("soundrenaline", null, Event.Label.LATEST, null));
        events.tambah(new Event(3, "Lomba Sihir: Konser Ujung Dunia", LocalDateTime.of(2026, 11, 21, 19, 0),
                "Jakarta", "Konser Lomba Sihir, perayaan lagu-lagu mereka bersama para penonton setia.", Event.Status.AKTIF)
                .tampilan("lomba-sihir", "lomba-sihir", Event.Label.LATEST, null));
        events.tambah(new Event(4, "My Chemical Romance", LocalDateTime.of(2026, 11, 22, 19, 30),
                "Jakarta", "Band rock alternatif asal Amerika Serikat tampil membawakan lagu-lagu andalannya.", Event.Status.AKTIF)
                .tampilan("mcr", "mcr", Event.Label.TRENDING, null));
        events.tambah(new Event(5, "Rony Parulian Showcase", LocalDateTime.of(2026, 11, 24, 20, 0),
                "Jakarta", "Showcase intim Rony Parulian dengan penampilan langsung dan suasana hangat.", Event.Status.AKTIF)
                .tampilan("parulian", null, Event.Label.LATEST, null));
        events.tambah(new Event(6, "The Jesus and Mary Chain", LocalDateTime.of(2026, 11, 27, 20, 0),
                "Jakarta", "Band alternatif rock asal Skotlandia dengan suara khas penuh feedback gitar.", Event.Status.AKTIF)
                .tampilan("jamc", "jamc", Event.Label.TRENDING, null));
        events.tambah(new Event(7, "Simple Plan Tour", LocalDateTime.of(2026, 11, 27, 19, 30),
                "Jakarta", "Band pop punk asal Kanada kembali menyapa penggemar Indonesia lewat tur mereka.", Event.Status.AKTIF)
                .tampilan("simple-plan", "simple-plan", Event.Label.TRENDING, null));
        events.tambah(new Event(8, "Simple Plan Tour", LocalDateTime.of(2026, 11, 28, 19, 30),
                "Surabaya", "Band pop punk asal Kanada tampil di Surabaya dalam rangkaian tur Indonesia.", Event.Status.AKTIF)
                .tampilan("simple-plan", null, Event.Label.LATEST, null));
        events.tambah(new Event(9, "Kings of Convenience Asia Tour", LocalDateTime.of(2026, 11, 28, 19, 30),
                "Jakarta", "Duo asal Norwegia dengan harmoni akustik yang tenang, tampil dua malam di Jakarta.", Event.Status.AKTIF)
                .tampilan("kings-of-convenience", "kings-of-convenience", Event.Label.HIGHLIGHTS, LocalDateTime.of(2026, 11, 29, 22, 0)));
        events.tambah(new Event(10, "Joyland Sessions", LocalDateTime.of(2026, 11, 28, 15, 0),
                "Jakarta", "Rangkaian sesi musik Joyland dengan lineup lintas negara dalam satu hari.", Event.Status.AKTIF)
                .tampilan("joyland", "joyland", Event.Label.LATEST, null));
        events.tambah(new Event(11, "BOYNEXTDOOR Tour KNOCK ON Vol.2", LocalDateTime.of(2026, 12, 5, 18, 0),
                "Tangerang", "Boy group asal Korea Selatan menggelar konser tur KNOCK ON Vol.2.", Event.Status.AKTIF)
                .tampilan("boynextdoor", null, Event.Label.TRENDING, null));
        events.tambah(new Event(12, "5 Seconds of Summer", LocalDateTime.of(2026, 12, 6, 19, 30),
                "Jakarta", "Band pop rock asal Australia hadir dengan penampilan live penuh energi.", Event.Status.AKTIF)
                .tampilan("5sos", null, Event.Label.TRENDING, null));
        events.tambah(new Event(13, "Boyz II Men + Dewa19", LocalDateTime.of(2026, 12, 9, 19, 30),
                "Jakarta", "Kolaborasi malam musik antara grup vokal R&B Boyz II Men dan band Indonesia Dewa 19.", Event.Status.AKTIF)
                .tampilan("boyz2men-dewa19", "boyz2men-dewa19", Event.Label.HIGHLIGHTS, null));
        events.tambah(new Event(14, "Djakarta Warehouse Project", LocalDateTime.of(2026, 12, 11, 16, 0),
                "Jakarta", "Festival musik elektronik tahunan selama tiga hari dengan panggung megah.", Event.Status.AKTIF)
                .tampilan("dwp", null, Event.Label.HIGHLIGHTS, LocalDateTime.of(2026, 12, 13, 23, 59)));
        events.tambah(new Event(15, "KAVANA: Second Act Asia Tour", LocalDateTime.of(2026, 12, 12, 20, 0),
                "Jakarta", "Penyanyi KAVANA membawakan tur Second Act Asia dengan suasana R&B yang intim.", Event.Status.AKTIF)
                .tampilan("kavana", null, Event.Label.LATEST, null));
        events.tambah(new Event(16, "JKT48 15th Anniversary Concert", LocalDateTime.of(2026, 12, 19, 15, 0),
                "Surabaya", "Konser perayaan 15 tahun JKT48 bersama para member dan penggemar.", Event.Status.AKTIF)
                .tampilan("jkt48", null, Event.Label.TRENDING, null));
        events.tambah(new Event(17, "BTS World Tour ARIRANG", LocalDateTime.of(2026, 12, 26, 19, 0),
                "Jakarta", "Grup K-pop BTS menggelar tur dunia ARIRANG dengan beberapa hari pertunjukan di Jakarta.", Event.Status.AKTIF)
                .tampilan("bts", "bts", Event.Label.HIGHLIGHTS, LocalDateTime.of(2026, 12, 29, 22, 0)));

        zonas.tambah(new Zona(1, 1, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(2, 1, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(3, 2, "Regular", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(4, 3, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(5, 3, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(6, 4, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(7, 4, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(8, 5, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(9, 5, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(10, 6, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(11, 6, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(12, 7, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(13, 7, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(14, 8, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(15, 8, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(16, 9, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(17, 9, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(18, 10, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(19, 10, "Regular", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(20, 11, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(21, 11, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(22, 12, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(23, 12, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(24, 13, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(25, 13, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(26, 14, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(27, 14, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(28, 15, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(29, 15, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(30, 16, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(31, 16, "Festival", Zona.Tipe.FREE_SEATING));
        zonas.tambah(new Zona(32, 17, "VIP", Zona.Tipe.NUMBERED));
        zonas.tambah(new Zona(33, 17, "Festival", Zona.Tipe.FREE_SEATING));

        tikets.tambah(Tiket.buat("VIP", 1, 1, "VIP", 3500000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 2, 2, "Festival", 1800000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 3, 2, "Early Bird", 1500000, 60));
        tikets.tambah(Tiket.buat("FESTIVAL", 4, 3, "Regular", 350000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 5, 3, "Early Bird", 275000, 60));
        tikets.tambah(Tiket.buat("VIP", 6, 4, "VIP", 650000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 7, 5, "Festival", 400000, 150));
        tikets.tambah(Tiket.buat("VIP", 8, 6, "VIP", 3200000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 9, 7, "Festival", 1650000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 10, 7, "Early Bird", 1400000, 60));
        tikets.tambah(Tiket.buat("VIP", 11, 8, "VIP", 450000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 12, 9, "Festival", 250000, 150));
        tikets.tambah(Tiket.buat("VIP", 13, 10, "VIP", 1500000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 14, 11, "Festival", 950000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 15, 11, "Early Bird", 800000, 60));
        tikets.tambah(Tiket.buat("VIP", 16, 12, "VIP", 1700000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 17, 13, "Festival", 950000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 18, 13, "Early Bird", 800000, 60));
        tikets.tambah(Tiket.buat("VIP", 19, 14, "VIP", 1500000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 20, 15, "Festival", 850000, 150));
        tikets.tambah(Tiket.buat("VIP", 21, 16, "VIP", 2200000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 22, 17, "Festival", 1250000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 23, 17, "Early Bird", 1050000, 60));
        tikets.tambah(Tiket.buat("VIP", 24, 18, "VIP", 1200000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 25, 19, "Regular", 450000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 26, 19, "Early Bird", 350000, 60));
        tikets.tambah(Tiket.buat("VIP", 27, 20, "VIP", 2800000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 28, 21, "Festival", 1600000, 150));
        tikets.tambah(Tiket.buat("VIP", 29, 22, "VIP", 3000000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 30, 23, "Festival", 1500000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 31, 23, "Early Bird", 1250000, 60));
        tikets.tambah(Tiket.buat("VIP", 32, 24, "VIP", 2900000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 33, 25, "Festival", 1400000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 34, 25, "Early Bird", 1100000, 60));
        tikets.tambah(Tiket.buat("VIP", 35, 26, "VIP", 2500000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 36, 27, "Festival", 1300000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 37, 27, "Early Bird", 1000000, 60));
        tikets.tambah(Tiket.buat("VIP", 38, 28, "VIP", 2400000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 39, 29, "Festival", 1200000, 150));
        tikets.tambah(Tiket.buat("VIP", 40, 30, "VIP", 1200000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 41, 31, "Festival", 600000, 150));
        tikets.tambah(Tiket.buat("EARLY_BIRD", 42, 31, "Early Bird", 450000, 60));
        tikets.tambah(Tiket.buat("VIP", 43, 32, "VIP", 6500000, 24));
        tikets.tambah(Tiket.buat("FESTIVAL", 44, 33, "Festival", 3200000, 150));

        DataSeat seats = DataSeat.getInstance();
        int[] zonaBernomor = {1, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32};
        for (int zid : zonaBernomor)
            for (int i = 1; i <= 24; i++)
                seats.tambah(new Seat(seats.idBerikutnya(), zid, String.format("A%02d", i), Seat.Status.AVAILABLE));
    }
}
