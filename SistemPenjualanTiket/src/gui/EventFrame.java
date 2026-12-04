package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Event;
import service.EventService;

/**
 * Halaman admin: kelola event (CRUD).
 *
 * Tampilan:
 * 1. DAFTAR - tabel event dan tombol pengelolaan.
 * 2. FORM   - form tambah atau ubah event.
 *
 * Tanggal event dipilih melalui kalender bawaan Swing.
 * Waktu tetap diisi secara manual.
 */
public class EventFrame extends JPanel implements Refreshable {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final String KARTU_DAFTAR = "daftar";
    private static final String KARTU_FORM = "form";

    private final EventService service = new EventService();

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);

    // ================= FORM =================

    private final JTextField txtNama = Tema.input();

    // Tanggal dipilih melalui kalender
    private final JTextField txtTanggal = Tema.input();

    // Waktu tetap diisi manual
    private final JTextField txtWaktu = Tema.input();

    private final JButton btnKalender = Tema.sekunder("Pilih Tanggal");

    private final JTextField txtLokasi = Tema.input();
    private final JTextField txtPoster = Tema.input();

    private final JComboBox<Event.Label> cmbLabel =
            new JComboBox<>(Event.Label.values());

    private final JComboBox<Event.Status> cmbStatus =
            new JComboBox<>(Event.Status.values());

    private final JTextArea txtDeskripsi = new JTextArea(4, 20);

    private final JLabel lblJudulForm =
            Tema.label("Tambah Event", Tema.FONT_H2, Tema.INK);

    private final JButton btnSimpan = Tema.utama("Simpan");
    private final JButton btnKembali = Tema.sekunder("Kembali ke Daftar");

    // ================= DAFTAR =================

    private final DefaultTableModel model =
            Tema.modelTabel("ID", "Event", "Tanggal", "Lokasi", "Label", "Status");

    private final JTable tabel = Tema.tabel(model);

    private final JButton btnTambah = Tema.utama("+ Tambah Event");
    private final JButton btnUbah = Tema.teal("Ubah Event");
    private final JButton btnToggle = Tema.sekunder("Aktifkan / Nonaktifkan");
    private final JButton btnHapus = Tema.bahaya("Hapus");

    private Event dipilih;


    // ================= CONSTRUCTOR =================

    public EventFrame() {
        super(new BorderLayout());

        setBackground(Tema.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        isi.setOpaque(false);

        isi.add(buatDaftar(), KARTU_DAFTAR);
        isi.add(buatForm(), KARTU_FORM);

        add(isi, BorderLayout.CENTER);

        pasangEvent();

        kartu.show(isi, KARTU_DAFTAR);
    }

    // ================= TAMPILAN DAFTAR EVENT =================

    private JPanel buatDaftar() {

        JPanel hal = new JPanel(new BorderLayout(0, 14));
        hal.setOpaque(false);

        hal.add(
                Tema.judulHalaman(
                        "Daftar Event",
                        "Klik baris untuk memilih, klik dua kali untuk mengubah."
                ),
                BorderLayout.NORTH
        );

        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 12));

        k.add(Tema.scrollTabel(tabel), BorderLayout.CENTER);

        tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(300);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(150);

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);

        kiri.add(btnTambah);
        kiri.add(btnUbah);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);

        kanan.add(btnToggle);
        kanan.add(btnHapus);

        aksi.add(kiri, BorderLayout.WEST);
        aksi.add(kanan, BorderLayout.EAST);

        k.add(aksi, BorderLayout.SOUTH);

        hal.add(k, BorderLayout.CENTER);

        return hal;
    }

    // ================= TAMPILAN FORM EVENT =================

    private JPanel buatForm() {

        JPanel hal = new JPanel(new BorderLayout(0, 14));
        hal.setOpaque(false);

        hal.add(
                Tema.judulHalaman(
                        "Form Event",
                        "Isi data event, pilih tanggal melalui kalender, lalu tekan Simpan."
                ),
                BorderLayout.NORTH
        );

        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 12));

        k.add(lblJudulForm, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        Tema.styleInput(txtDeskripsi);

        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);

        txtTanggal.setEditable(false);
        txtTanggal.setToolTipText("Pilih tanggal melalui tombol kalender.");

        txtWaktu.setToolTipText("Format waktu: HH:mm, contoh 19:00");

        txtPoster.setToolTipText(
                "Nama file di folder gambar/poster, tanpa .jpg (contoh: mcr)"
        );

        cmbStatus.setFont(Tema.FONT);
        cmbLabel.setFont(Tema.FONT);

        // Panel tanggal, waktu, dan tombol kalender
        JPanel panelTanggal = new JPanel(new BorderLayout(8, 0));
        panelTanggal.setOpaque(false);

        JPanel tanggalWaktu = new JPanel(new GridLayout(1, 2, 8, 0));
        tanggalWaktu.setOpaque(false);

        tanggalWaktu.add(txtTanggal);
        tanggalWaktu.add(txtWaktu);

        panelTanggal.add(tanggalWaktu, BorderLayout.CENTER);
        panelTanggal.add(btnKalender, BorderLayout.EAST);

        Tema.field(form, 0, 0, 1, "Nama Event", txtNama);

        Tema.field(
                form, 1, 0, 1,
                "Tanggal & waktu (pilih tanggal dan isi jam)",
                panelTanggal
        );

        Tema.field(form, 0, 1, 1, "Lokasi", txtLokasi);
        Tema.field(form, 1, 1, 1, "Status", cmbStatus);

        Tema.field(
                form, 0, 2, 1,
                "Nama file poster (tanpa .jpg)",
                txtPoster
        );

        Tema.field(form, 1, 2, 1, "Label halaman depan", cmbLabel);

        Tema.field(form, 0, 3, 2, "Deskripsi", txtDeskripsi);

        k.add(form, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);

        aksi.add(btnSimpan);
        aksi.add(btnKembali);

        k.add(aksi, BorderLayout.SOUTH);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);

        pembungkus.add(k, BorderLayout.NORTH);

        hal.add(pembungkus, BorderLayout.CENTER);

        return hal;
    }

    // ================= EVENT HANDLING =================

    private void pasangEvent() {

        btnTambah.addActionListener(e -> bukaFormTambah());

        btnUbah.addActionListener(e -> {

            Event ev = eventTerpilihTabel();

            if (ev == null) {
                Tema.info(this, "Pilih event pada tabel terlebih dahulu.");
                return;
            }

            bukaFormUbah(ev);
        });

        tabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {

                    Event ev = eventTerpilihTabel();

                    if (ev != null) {
                        bukaFormUbah(ev);
                    }
                }
            }
        });

        btnToggle.addActionListener(e -> {

            Event ev = eventTerpilihTabel();

            if (ev == null) {
                Tema.info(this, "Pilih event pada tabel terlebih dahulu.");
                return;
            }

            try {
                service.toggleStatus(ev);
                refresh();

            } catch (RuntimeException ex) {
                Tema.error(this, ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {

            Event ev = eventTerpilihTabel();

            if (ev == null) {
                Tema.info(this, "Pilih event pada tabel terlebih dahulu.");
                return;
            }

            if (!Tema.konfirmasi(
                    this,
                    "Hapus event \"" + ev.getNama() + "\"?"
            )) {
                return;
            }

            try {
                service.hapus(ev);
                refresh();

            } catch (RuntimeException ex) {
                Tema.error(this, ex.getMessage());
            }
        });

        btnKalender.addActionListener(e -> tampilkanKalender());

        btnSimpan.addActionListener(e -> simpan());

        btnKembali.addActionListener(e -> kembaliKeDaftar());
    }

    // ================= KALENDER =================

    private void tampilkanKalender() {

        LocalDate tanggalAwal = LocalDate.now();

        // Jika tanggal sudah dipilih, kalender dibuka pada bulan tersebut.
        try {
            if (!txtTanggal.getText().trim().isEmpty()) {
                tanggalAwal = LocalDate.parse(
                        txtTanggal.getText().trim(),
                        FORMAT_TANGGAL
                );
            }
        } catch (DateTimeParseException ignored) {
        }

        final YearMonth[] bulan = {
            YearMonth.from(tanggalAwal)
        };

        Window pemilik = SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(
                pemilik,
                "Pilih Tanggal Event",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(10, 12));

        JPanel utama = new JPanel(new BorderLayout(8, 12));
        utama.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        utama.setBackground(Color.WHITE);

        // Bagian atas kalender
        JPanel navigasi = new JPanel(new BorderLayout(10, 0));
        navigasi.setOpaque(false);

        JButton btnSebelumnya = new JButton("<");
        JButton btnBerikutnya = new JButton(">");

        JLabel lblBulan = new JLabel("", SwingConstants.CENTER);
        lblBulan.setFont(Tema.FONT_H2);
        lblBulan.setForeground(Tema.INK);

        navigasi.add(btnSebelumnya, BorderLayout.WEST);
        navigasi.add(lblBulan, BorderLayout.CENTER);
        navigasi.add(btnBerikutnya, BorderLayout.EAST);

        // Bagian tanggal kalender
        JPanel kalender = new JPanel(new GridLayout(0, 7, 5, 5));
        kalender.setOpaque(false);

        utama.add(navigasi, BorderLayout.NORTH);
        utama.add(kalender, BorderLayout.CENTER);

        dialog.add(utama, BorderLayout.CENTER);

        // Tombol navigasi bulan
        btnSebelumnya.addActionListener(e -> {
            bulan[0] = bulan[0].minusMonths(1);
            isiKalender(kalender, lblBulan, bulan, dialog);
        });

        btnBerikutnya.addActionListener(e -> {
            bulan[0] = bulan[0].plusMonths(1);
            isiKalender(kalender, lblBulan, bulan, dialog);
        });

        isiKalender(kalender, lblBulan, bulan, dialog);

        dialog.setSize(380, 390);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void isiKalender(
            JPanel kalender,
            JLabel lblBulan,
            YearMonth[] bulan,
            JDialog dialog
    ) {

        kalender.removeAll();

        @SuppressWarnings("deprecation")
        Locale indonesia = new Locale("id", "ID");

        lblBulan.setText(
                bulan[0].format(
                        DateTimeFormatter.ofPattern("MMMM yyyy", indonesia)
                )
        );

        // Nama hari dimulai dari Senin.
        String[] namaHari = {
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
        };

        for (String hari : namaHari) {

            JLabel label = new JLabel(hari, SwingConstants.CENTER);
            label.setFont(Tema.FONT);
            label.setForeground(Tema.INK);

            kalender.add(label);
        }

        LocalDate tanggalPertama = bulan[0].atDay(1);

        int hariPertama = tanggalPertama.getDayOfWeek().getValue() - 1;

        int jumlahHari = bulan[0].lengthOfMonth();

        // Ruang kosong sebelum tanggal 1.
        for (int i = 0; i < hariPertama; i++) {
            kalender.add(new JLabel(""));
        }

        // Tombol tanggal.
        for (int hari = 1; hari <= jumlahHari; hari++) {

            final LocalDate tanggalDipilih = bulan[0].atDay(hari);

            JButton tombolHari = new JButton(String.valueOf(hari));

            tombolHari.setFocusPainted(false);
            tombolHari.setFont(Tema.FONT);
            tombolHari.setMargin(new Insets(5, 5, 5, 5));

            tombolHari.addActionListener(e -> {

                txtTanggal.setText(
                        tanggalDipilih.format(FORMAT_TANGGAL)
                );

                dialog.dispose();
            });

            kalender.add(tombolHari);
        }

        kalender.revalidate();
        kalender.repaint();
    }

    // ================= SIMPAN EVENT =================

    private void simpan() {

        try {

            if (dipilih == null) {

                service.tambah(
                        txtNama.getText(),
                        parseTanggal(),
                        txtLokasi.getText(),
                        txtDeskripsi.getText(),
                        (Event.Status) cmbStatus.getSelectedItem(),
                        txtPoster.getText(),
                        (Event.Label) cmbLabel.getSelectedItem()
                );

                Tema.info(this, "Event berhasil ditambahkan.");

            } else {

                service.ubah(
                        dipilih,
                        txtNama.getText(),
                        parseTanggal(),
                        txtLokasi.getText(),
                        txtDeskripsi.getText(),
                        (Event.Status) cmbStatus.getSelectedItem(),
                        txtPoster.getText(),
                        (Event.Label) cmbLabel.getSelectedItem()
                );

                Tema.info(this, "Perubahan event berhasil disimpan.");
            }

            kembaliKeDaftar();

        } catch (RuntimeException ex) {

            Tema.error(this, ex.getMessage());
        }
    }

    // ================= TAMBAH EVENT =================

    private void bukaFormTambah() {

        dipilih = null;

        txtNama.setText("");
        txtTanggal.setText("");
        txtWaktu.setText("");

        txtLokasi.setText("");
        txtDeskripsi.setText("");
        txtPoster.setText("");

        cmbLabel.setSelectedItem(Event.Label.LATEST);
        cmbStatus.setSelectedIndex(0);

        lblJudulForm.setText("Tambah Event");

        kartu.show(isi, KARTU_FORM);

        txtNama.requestFocusInWindow();
    }

    // ================= UBAH EVENT =================

    private void bukaFormUbah(Event ev) {

        dipilih = ev;

        txtNama.setText(ev.getNama());

        txtTanggal.setText(
                ev.getTanggal().format(FORMAT_TANGGAL)
        );

        txtWaktu.setText(
                ev.getTanggal().format(FORMAT_WAKTU)
        );

        txtLokasi.setText(ev.getLokasi());
        txtDeskripsi.setText(ev.getDeskripsi());

        cmbStatus.setSelectedItem(ev.getStatus());

        txtPoster.setText(
                ev.getPoster() == null ? "" : ev.getPoster()
        );

        cmbLabel.setSelectedItem(ev.getLabel());

        lblJudulForm.setText("Ubah Event (ID " + ev.getId() + ")");

        kartu.show(isi, KARTU_FORM);

        txtNama.requestFocusInWindow();
    }

    // ================= PARSE TANGGAL =================

    private LocalDateTime parseTanggal() {

        try {

            String tanggal = txtTanggal.getText().trim();
            String waktu = txtWaktu.getText().trim();

            if (tanggal.isEmpty()) {
                throw new IllegalArgumentException(
                        "Silakan pilih tanggal event melalui kalender."
                );
            }

            if (waktu.isEmpty()) {
                throw new IllegalArgumentException(
                        "Waktu event harus diisi. Contoh: 19:00"
                );
            }

            LocalDate tanggalEvent = LocalDate.parse(
                    tanggal,
                    FORMAT_TANGGAL
            );

            LocalTime waktuEvent = LocalTime.parse(
                    waktu,
                    FORMAT_WAKTU
            );

            return LocalDateTime.of(tanggalEvent, waktuEvent);

        } catch (DateTimeParseException ex) {

            throw new IllegalArgumentException(
                    "Tanggal atau waktu tidak valid. "
                    + "Gunakan format waktu HH:mm, contoh 19:00."
            );
        }
    }

    // ================= EVENT TERPILIH =================

    private Event eventTerpilihTabel() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return null;
        }

        int id = (int) model.getValueAt(
                tabel.convertRowIndexToModel(baris),
                0
        );

        return collection.DataEvent.getInstance().cari(id);
    }

    // ================= KEMBALI KE DAFTAR =================

    private void kembaliKeDaftar() {

        dipilih = null;

        refresh();

        kartu.show(isi, KARTU_DAFTAR);
    }

    // ================= REFRESH =================

    @Override
    public void refresh() {

        model.setRowCount(0);

        for (Event e : service.semua()) {

            model.addRow(new Object[]{
                e.getId(),
                e.getNama(),
                Tema.tanggal(e.getTanggal()),
                e.getLokasi(),
                e.getLabel().getTeks(),
                e.getStatus()
            });
        }

        if (dipilih == null) {
            kartu.show(isi, KARTU_DAFTAR);
        }
    }
}
