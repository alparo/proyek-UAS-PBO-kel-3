package model;

import java.time.LocalDateTime;

/** Entitas event/konser. */
public class Event {
    public enum Status { AKTIF, NONAKTIF }
    /** Kelompok tampilan di halaman depan pembeli (tab Highlights / Trending / Latest). */
    public enum Label {
        HIGHLIGHTS("Highlights"), TRENDING("Trending"), LATEST("Latest");
        private final String teks;
        Label(String teks) { this.teks = teks; }
        public String getTeks() { return teks; }
        @Override public String toString() { return teks; }
    }

    private int id;
    private String nama;
    private LocalDateTime tanggal;
    private String lokasi;
    private String deskripsi;
    private Status status;
    private LocalDateTime tanggalSelesai;   // null = konser satu hari
    private String poster;                  // nama file di gambar/poster (tanpa ekstensi)
    private String spotlight;               // nama file di gambar/spotlight; null = tidak tampil di Spotlight
    private Label label = Label.LATEST;

    public Event(int id, String nama, LocalDateTime tanggal, String lokasi, String deskripsi, Status status) {
        this.id = id; this.nama = nama; this.tanggal = tanggal;
        this.lokasi = lokasi; this.deskripsi = deskripsi; this.status = status;
    }

    /** Mengisi data tampilan (gambar, label, tanggal selesai); mengembalikan objek ini supaya bisa dirangkai. */
    public Event tampilan(String poster, String spotlight, Label label, LocalDateTime tanggalSelesai) {
        this.poster = poster; this.spotlight = spotlight;
        this.label = label == null ? Label.LATEST : label;
        this.tanggalSelesai = tanggalSelesai;
        return this;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public LocalDateTime getTanggal() { return tanggal; }
    public String getLokasi() { return lokasi; }
    public String getDeskripsi() { return deskripsi; }
    public Status getStatus() { return status; }
    public LocalDateTime getTanggalSelesai() { return tanggalSelesai; }
    public String getPoster() { return poster; }
    public String getSpotlight() { return spotlight; }
    public Label getLabel() { return label; }
    public boolean isAktif() { return status == Status.AKTIF; }

    public void setNama(String nama) { this.nama = nama; }
    public void setTanggal(LocalDateTime tanggal) { this.tanggal = tanggal; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public void setStatus(Status status) { this.status = status; }
    public void setTanggalSelesai(LocalDateTime t) { this.tanggalSelesai = t; }
    public void setPoster(String poster) { this.poster = poster; }
    public void setSpotlight(String spotlight) { this.spotlight = spotlight; }
    public void setLabel(Label label) { this.label = label == null ? Label.LATEST : label; }

    @Override public String toString() { return nama; }
}
