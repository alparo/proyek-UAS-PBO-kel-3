package service;

import collection.*;
import database.EventDAO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Event;
import model.Zona;

public class EventService {
    private final DataEvent dataEvent = DataEvent.getInstance();
    private final DataZona dataZona = DataZona.getInstance();
    private final DataTiket dataTiket = DataTiket.getInstance();
    private final DataSeat dataSeat = DataSeat.getInstance();
    private final DataTransaksi dataTrx = DataTransaksi.getInstance();
    private final EventDAO dao = new EventDAO();

    private void validasi(String nama, LocalDateTime tanggal, String lokasi) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama event wajib diisi.");
        if (tanggal == null) throw new IllegalArgumentException("Tanggal event wajib diisi.");
        if (lokasi == null || lokasi.trim().isEmpty()) throw new IllegalArgumentException("Lokasi wajib diisi.");
    }

    public Event tambah(String nama, LocalDateTime tanggal, String lokasi, String deskripsi, Event.Status status) {
        return tambah(nama, tanggal, lokasi, deskripsi, status, null, Event.Label.LATEST);
    }

    public void ubah(Event e, String nama, LocalDateTime tanggal, String lokasi, String deskripsi, Event.Status status) {
        ubah(e, nama, tanggal, lokasi, deskripsi, status, e.getPoster(), e.getLabel());
    }

    public Event tambah(String nama, LocalDateTime tanggal, String lokasi, String deskripsi, Event.Status status,
                        String poster, Event.Label label) {
        validasi(nama, tanggal, lokasi);
        Event e = new Event(dataEvent.idBerikutnya(), nama.trim(), tanggal, lokasi.trim(), deskripsi.trim(), status)
                .tampilan(kosongJadiNull(poster), null, label, null);
        dao.tambah(e);          // simpan ke database dulu; kalau gagal, memori tidak berubah
        dataEvent.tambah(e);
        return e;
    }

    private static String kosongJadiNull(String s) { return s == null || s.trim().isEmpty() ? null : s.trim(); }

    public void ubah(Event e, String nama, LocalDateTime tanggal, String lokasi, String deskripsi, Event.Status status,
                     String poster, Event.Label label) {
        validasi(nama, tanggal, lokasi);
        Event salinan = new Event(e.getId(), nama.trim(), tanggal, lokasi.trim(), deskripsi.trim(), status)
                .tampilan(kosongJadiNull(poster), e.getSpotlight(), label, e.getTanggalSelesai());
        dao.ubah(salinan);
        e.setPoster(salinan.getPoster());
        e.setLabel(salinan.getLabel());
        e.setNama(salinan.getNama());
        e.setTanggal(tanggal);
        e.setLokasi(salinan.getLokasi());
        e.setDeskripsi(salinan.getDeskripsi());
        e.setStatus(status);
    }

    public void toggleStatus(Event e) {
        Event.Status baru = e.isAktif() ? Event.Status.NONAKTIF : Event.Status.AKTIF;
        Event salinan = new Event(e.getId(), e.getNama(), e.getTanggal(), e.getLokasi(), e.getDeskripsi(), baru)
                .tampilan(e.getPoster(), e.getSpotlight(), e.getLabel(), e.getTanggalSelesai());
        dao.ubah(salinan);
        e.setStatus(baru);
    }

    public void hapus(Event e) {
        if (dataTrx.adaTransaksiEvent(e.getId()))
            throw new IllegalStateException("Event sudah memiliki transaksi. Nonaktifkan saja agar riwayat tetap aman.");
        dao.hapus(e.getId());
        // cascade di memori: zona -> tiket & kursi
        for (Zona z : new ArrayList<>(dataZona.byEvent(e.getId()))) {
            for (var t : new ArrayList<>(dataTiket.byZona(z.getId()))) dataTiket.hapus(t);
            dataSeat.hapusByZona(z.getId());
            dataZona.hapus(z);
        }
        dataEvent.hapus(e);
    }

    public List<Event> semua() { return dataEvent.semua(); }
    public List<Event> aktif() { return dataEvent.aktif(); }
}
