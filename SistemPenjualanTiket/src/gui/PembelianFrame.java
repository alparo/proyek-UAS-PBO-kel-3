
package gui;

import collection.DataSeat;
import collection.DataZona;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import model.*;
import model.Event;
import service.AuthService;
import service.EventService;
import service.TiketService;
import service.TransaksiService;

public class PembelianFrame extends JPanel implements Refreshable {

    private final EventService eventService = new EventService();
    private final TiketService tiketService = new TiketService();
    private final TransaksiService trxService = new TransaksiService();
    private final Runnable keTiketSaya;

    private final JPanel konten = new JPanel(new BorderLayout());
    private JPanel gridEvent;
    private JTextField txtCari;

    private Event eventDipilih;
    private Tiket tiketDipilih;
    private int qty = 1;

    private final Set<Integer> kursiDipilih = new LinkedHashSet<>();

    private Event.Label filter = null;

    public PembelianFrame(Runnable keTiketSaya) {
        super(new BorderLayout());

        this.keTiketSaya = keTiketSaya;

        setBackground(Tema.BG);
        konten.setBackground(Tema.BG);

        add(konten, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        eventDipilih = null;
        tiketDipilih = null;
        kursiDipilih.clear();

        tampilDaftar();
    }

    private void ganti(JComponent c) {
        konten.removeAll();
        konten.add(c, BorderLayout.CENTER);
        konten.revalidate();
        konten.repaint();
    }

    private JPanel kembali(Runnable aksi) {
        JButton b = Tema.sekunder("← Kembali");
        b.addActionListener(e -> aksi.run());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(b);

        return p;
    }

    private static class LebarPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // =========================================================
    // LANGKAH 1: DAFTAR EVENT
    // =========================================================

    private void tampilDaftar() {

        JPanel hal = Tema.halaman();

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        atas.add(
                Tema.judulHalaman(
                        "Event pilihan untukmu",
                        "Cari pengalaman seru berikutnya."
                ),
                BorderLayout.WEST
        );

        txtCari = Tema.input();
        txtCari.setPreferredSize(new Dimension(260, 38));
        txtCari.setToolTipText("Cari nama event...");

        JPanel kanan = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 10)
        );

        kanan.setOpaque(false);
        kanan.add(Tema.muted("Cari:"));
        kanan.add(txtCari);

        atas.add(kanan, BorderLayout.EAST);
        hal.add(atas, BorderLayout.NORTH);

        LebarPanel isi = new LebarPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        if (!Gambar.ditemukan()) {
            JLabel peringatan = Tema.label(
                    "<html><div style='width:700px'><b>Foto konser & Spotlight belum tampil.</b> "
                    + Gambar.pesanMasalah() + "</div></html>",
                    Tema.FONT,
                    Tema.DANGER
            );

            peringatan.setAlignmentX(Component.LEFT_ALIGNMENT);
            peringatan.setBorder(new EmptyBorder(0, 0, 10, 0));

            isi.add(peringatan);
        }

        SpotlightPanel spotlight = new SpotlightPanel(
                eventService.aktif(),
                e -> {
                    eventDipilih = e;
                    tiketDipilih = null;
                    tampilDetail();
                }
        );

        if (!spotlight.kosong()) {

            JLabel jdl = Tema.label(
                    "Spotlight",
                    Tema.FONT_H2,
                    Tema.INK
            );

            jdl.setAlignmentX(Component.LEFT_ALIGNMENT);
            jdl.setBorder(new EmptyBorder(0, 0, 4, 0));

            isi.add(jdl);

            spotlight.setAlignmentX(Component.LEFT_ALIGNMENT);
            spotlight.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 290)
            );

            isi.add(spotlight);
            isi.add(Box.createVerticalStrut(10));
        }

        JPanel barisPil = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        barisPil.setOpaque(false);
        barisPil.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisPil.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44)
        );

        ButtonGroup grup = new ButtonGroup();

        Pil semua = new Pil("Semua");
        Pil highlights = new Pil("★  Highlights");
        Pil trending = new Pil("↗  Trending");
        Pil latest = new Pil("✦  Latest");

        semua.setSelected(true);
        filter = null;

        Object[][] daftarPil = {
            {semua, null},
            {highlights, Event.Label.HIGHLIGHTS},
            {trending, Event.Label.TRENDING},
            {latest, Event.Label.LATEST}
        };

        for (Object[] p : daftarPil) {

            Pil pil = (Pil) p[0];
            Event.Label lb = (Event.Label) p[1];

            grup.add(pil);
            barisPil.add(pil);

            pil.addActionListener(e -> {
                filter = lb;
                txtCari.setText("");
                isiDaftar("");
            });
        }

        isi.add(barisPil);
        isi.add(Box.createVerticalStrut(12));

        gridEvent = new JPanel(new GridLayout(0, 3, 16, 16));
        gridEvent.setOpaque(false);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.setAlignmentX(Component.LEFT_ALIGNMENT);
        pembungkus.add(gridEvent, BorderLayout.NORTH);

        isi.add(pembungkus);

        hal.add(Tema.scroll(isi), BorderLayout.CENTER);

        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (!txtCari.getText().trim().isEmpty()) {
                    filter = null;
                    semua.setSelected(true);
                }

                isiDaftar(txtCari.getText());
            }
        });

        isiDaftar("");

        ganti(hal);
    }

    private void isiDaftar(String kata) {

        gridEvent.removeAll();

        String q = kata.trim().toLowerCase();
        int i = 0;

        for (Event e : eventService.aktif()) {

            if (!q.isEmpty()
                    && !e.getNama().toLowerCase().contains(q)) {
                continue;
            }

            if (q.isEmpty()
                    && filter != null
                    && e.getLabel() != filter) {
                continue;
            }

            gridEvent.add(kartuEvent(e, i++));
        }

        if (i == 0) {
            gridEvent.add(Tema.muted("Event tidak ditemukan."));
        }

        while (i > 0 && i % 3 != 0) {
            JPanel kosong = new JPanel();
            kosong.setOpaque(false);
            gridEvent.add(kosong);
            i++;
        }

        gridEvent.revalidate();
        gridEvent.repaint();
    }

    private JPanel kartuEvent(Event e, int indeks) {

        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(Tema.LINE));

        c.add(
                new PosterPanel(e, 250, e.getLabel().getTeks()),
                BorderLayout.NORTH
        );

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel teks = new JPanel(new GridLayout(0, 1, 0, 3));
        teks.setOpaque(false);

        JLabel nama = Tema.label(
                "<html><div style='width:240px'>" + e.getNama() + "</div></html>",
                new Font("SansSerif", Font.BOLD, 15),
                Tema.INK
        );

        nama.setVerticalAlignment(SwingConstants.TOP);
        nama.setPreferredSize(new Dimension(10, 40));

        JPanel atasTeks = new JPanel(new BorderLayout(0, 4));
        atasTeks.setOpaque(false);
        atasTeks.add(nama, BorderLayout.NORTH);

        teks.add(
                Tema.muted(
                        "▦  " + Tema.rentang(e)
                        + " · " + Tema.jam(e.getTanggal()).replace(" WIB", "")
                )
        );

        teks.add(Tema.muted("⌖  " + e.getLokasi()));

        atasTeks.add(teks, BorderLayout.CENTER);
        body.add(atasTeks, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        bawah.add(
                Tema.label(
                        "Mulai " + Tema.rupiah(tiketService.hargaMulai(e.getId())),
                        Tema.FONT_H2,
                        Tema.PINK
                ),
                BorderLayout.WEST
        );

        JButton btn = Tema.utama("Lihat Tiket");

        btn.addActionListener(ev -> {
            eventDipilih = e;
            tiketDipilih = null;
            tampilDetail();
        });

        bawah.add(btn, BorderLayout.EAST);
        body.add(bawah, BorderLayout.SOUTH);

        c.add(body, BorderLayout.CENTER);

        return c;
    }

    // =========================================================
    // LANGKAH 2: DETAIL EVENT DAN PILIH JENIS TIKET
    // =========================================================

    private void tampilDetail() {

        JPanel hal = Tema.halaman();
        hal.add(kembali(this::tampilDaftar), BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        Tema.Kartu info = new Tema.Kartu(new BorderLayout(20, 0));

        PosterPanel fotoKonser = new PosterPanel(
                eventDipilih,
                360,
                eventDipilih.getLabel().getTeks()
        );

        fotoKonser.setPreferredSize(new Dimension(290, 360));
        info.add(fotoKonser, BorderLayout.WEST);

        JPanel teksInfo = new JPanel();
        teksInfo.setOpaque(false);
        teksInfo.setLayout(new BoxLayout(teksInfo, BoxLayout.Y_AXIS));

        JLabel jdl = Tema.label(
                "<html><div style='width:430px'>"
                + eventDipilih.getNama()
                + "</div></html>",
                Tema.FONT_H1,
                Tema.INK
        );

        jdl.setAlignmentX(Component.LEFT_ALIGNMENT);
        teksInfo.add(jdl);
        teksInfo.add(Box.createVerticalStrut(12));

        String[][] rincian = {
            {
                "Hari, tanggal",
                Tema.hariLengkap(eventDipilih.getTanggal())
                + (eventDipilih.getTanggalSelesai() != null
                        ? "  s/d  " + Tema.hariLengkap(eventDipilih.getTanggalSelesai())
                        : "")
            },
            {"Waktu", Tema.jam(eventDipilih.getTanggal())},
            {"Lokasi", eventDipilih.getLokasi()}
        };

        for (String[] r : rincian) {

            JLabel l = Tema.label(
                    "<html><div style='width:430px'>"
                    + "<span style='color:#788196'>" + r[0] + "</span><br>"
                    + "<b>" + r[1] + "</b></div></html>",
                    Tema.FONT,
                    Tema.INK
            );

            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            teksInfo.add(l);
            teksInfo.add(Box.createVerticalStrut(8));
        }

        JLabel desk = Tema.label(
                "<html><div style='width:430px'>"
                + "<span style='color:#788196'>Tentang konser</span><br>"
                + eventDipilih.getDeskripsi()
                + "</div></html>",
                Tema.FONT,
                Tema.INK
        );

        desk.setAlignmentX(Component.LEFT_ALIGNMENT);
        teksInfo.add(desk);

        info.add(teksInfo, BorderLayout.CENTER);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        isi.add(info);
        isi.add(Box.createVerticalStrut(14));

        Tema.Kartu pilih = new Tema.Kartu(new BorderLayout(0, 10));

        pilih.add(
                Tema.label(
                        "Pilih jenis tiket",
                        Tema.FONT_H2,
                        Tema.INK
                ),
                BorderLayout.NORTH
        );

        JSpinner spn = new JSpinner(
                new SpinnerNumberModel(1, 1, 1, 1)
        );

        JLabel lblTotal = Tema.label(
                "Total sementara: -",
                Tema.FONT_H2,
                Tema.INK
        );

        JButton btnLanjut = Tema.utama("Lanjutkan →");

        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 8));
        daftar.setOpaque(false);

        ButtonGroup grup = new ButtonGroup();

        List<Tiket> tikets = tiketService.byEvent(eventDipilih.getId());

        for (Tiket t : tikets) {

            Zona z = DataZona.getInstance().cari(t.getZonaId());

            JPanel baris = new JPanel(new BorderLayout(10, 0));
            baris.setBackground(Color.WHITE);

            baris.setBorder(
                    new javax.swing.border.CompoundBorder(
                            new LineBorder(Tema.LINE, 1, true),
                            new EmptyBorder(10, 12, 10, 12)
                    )
            );

            // PERBAIKAN: pilihan menggunakan JENIS, bukan KATEGORI.
            JRadioButton rb = new JRadioButton(
                    "<html><b>" + t.getJenis() + "</b>"
                    + " &nbsp;<span style='color:#788196'>"
                    + (z.isNumbered() ? "Nomor kursi" : "Free seating")
                    + " · " + t.getBenefit()
                    + " · Stok " + t.getStok()
                    + "</span></html>"
            );

            rb.setOpaque(false);
            rb.setFont(Tema.FONT);
            rb.setEnabled(t.getStok() > 0);

            grup.add(rb);
            baris.add(rb, BorderLayout.CENTER);

            baris.add(
                    Tema.label(
                            Tema.rupiah(t.getHarga()),
                            Tema.FONT_H2,
                            Tema.PINK
                    ),
                    BorderLayout.EAST
            );

            daftar.add(baris);

            rb.addActionListener(e -> {

                tiketDipilih = t;

                int maks = Math.max(
                        1,
                        Math.min(t.getStok(), t.getMaksPerTransaksi())
                );

                spn.setModel(
                        new SpinnerNumberModel(1, 1, maks, 1)
                );

                lblTotal.setText(
                        "Total sementara: "
                        + Tema.rupiah(t.hitungTotal(1))
                );
            });
        }

        if (tikets.isEmpty()) {
            daftar.add(
                    Tema.muted("Belum ada jenis tiket untuk event ini.")
            );
        }

        pilih.add(daftar, BorderLayout.CENTER);

        spn.addChangeListener(e -> {

            if (tiketDipilih != null) {

                lblTotal.setText(
                        "Total sementara: "
                        + Tema.rupiah(
                                tiketDipilih.hitungTotal(
                                        (Integer) spn.getValue()
                                )
                        )
                );
            }
        });

        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        bawah.setOpaque(false);

        bawah.add(
                Tema.label("Jumlah tiket:", Tema.FONT_BOLD, Tema.INK)
        );

        spn.setPreferredSize(new Dimension(70, 34));

        bawah.add(spn);
        bawah.add(lblTotal);
        bawah.add(btnLanjut);

        pilih.add(bawah, BorderLayout.SOUTH);
        pilih.setAlignmentX(Component.LEFT_ALIGNMENT);

        isi.add(pilih);

        btnLanjut.addActionListener(e -> {

            if (tiketDipilih == null) {
                Tema.info(this, "Pilih jenis tiket dahulu.");
                return;
            }

            qty = (Integer) spn.getValue();

            kursiDipilih.clear();

            Zona z = DataZona.getInstance().cari(
                    tiketDipilih.getZonaId()
            );

            if (z.isNumbered()) {
                tampilKursi();
            } else {
                tampilCheckout();
            }
        });

        hal.add(Tema.scroll(isi), BorderLayout.CENTER);

        ganti(hal);
    }

    // =========================================================
    // LANGKAH 3: PILIH KURSI
    // =========================================================

    private static class KursiTombol extends JButton {

        private final boolean terjual;
        private boolean dipilih;

        KursiTombol(Seat s) {

            super(s.getNomor());

            terjual = !s.isTersedia();

            setFont(new Font("SansSerif", Font.BOLD, 11));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setEnabled(!terjual);

            setCursor(
                    Cursor.getPredefinedCursor(
                            terjual
                                    ? Cursor.DEFAULT_CURSOR
                                    : Cursor.HAND_CURSOR
                    )
            );
        }

        void setDipilih(boolean b) {
            dipilih = b;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color bg = terjual
                    ? new Color(0xEDF0F5)
                    : dipilih ? Tema.PINK : Tema.TEAL_SOFT;

            Color fg = terjual
                    ? new Color(0xA3AABA)
                    : dipilih ? Color.WHITE : new Color(0x078575);

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

            g2.setColor(fg);

            FontMetrics fm = g2.getFontMetrics(getFont());
            g2.setFont(getFont());

            g2.drawString(
                    getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2
            );

            g2.dispose();
        }
    }

    private void tampilKursi() {

        JPanel hal = Tema.halaman();
        hal.add(kembali(this::tampilDetail), BorderLayout.NORTH);

        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 12));

        k.add(
                Tema.label(
                        "Pilih " + qty + " kursi — " + tiketDipilih.getJenis(),
                        Tema.FONT_H2,
                        Tema.INK
                ),
                BorderLayout.NORTH
        );

        JLabel lblTerpilih = Tema.label(
                " ",
                Tema.FONT_BOLD,
                Tema.INK
        );

        JButton btnLanjut = Tema.utama("Lanjut Checkout →");
        btnLanjut.setEnabled(false);

        List<Seat> kursi = DataSeat.getInstance().byZona(
                tiketDipilih.getZonaId()
        );

        int kolom = 8;

        JPanel grid = new JPanel(
                new GridLayout(0, kolom, 8, 8)
        );

        grid.setOpaque(false);

        int baris = (kursi.size() + kolom - 1) / kolom;

        grid.setPreferredSize(
                new Dimension(
                        kolom * 62,
                        Math.max(1, baris) * 42
                )
        );

        Runnable perbarui = () -> {

            StringBuilder sb = new StringBuilder();

            for (int id : kursiDipilih) {

                sb.append(
                        sb.length() > 0 ? ", " : ""
                ).append(
                        DataSeat.getInstance().cari(id).getNomor()
                );
            }

            lblTerpilih.setText(
                    "Terpilih " + kursiDipilih.size()
                    + "/" + qty
                    + (sb.length() > 0 ? " : " + sb : "")
            );

            btnLanjut.setEnabled(kursiDipilih.size() == qty);
        };

        for (Seat s : kursi) {

            KursiTombol kt = new KursiTombol(s);

            kt.addActionListener(e -> {

                if (kursiDipilih.contains(s.getId())) {

                    kursiDipilih.remove(s.getId());

                } else if (kursiDipilih.size() < qty) {

                    kursiDipilih.add(s.getId());

                } else {

                    Tema.info(
                            this,
                            "Jumlah kursi sudah sesuai jumlah tiket (" + qty + ")."
                    );

                    return;
                }

                kt.setDipilih(kursiDipilih.contains(s.getId()));

                perbarui.run();
            });

            grid.add(kt);
        }

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);

        JLabel panggung = Tema.label(
                "P A N G G U N G",
                Tema.FONT_BOLD,
                Color.WHITE
        );

        panggung.setHorizontalAlignment(SwingConstants.CENTER);
        panggung.setOpaque(true);
        panggung.setBackground(Tema.NAVY);
        panggung.setBorder(new EmptyBorder(8, 0, 8, 0));

        tengah.add(panggung, BorderLayout.NORTH);

        JPanel wrapGrid = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        wrapGrid.setOpaque(false);
        wrapGrid.add(grid);

        tengah.add(Tema.scroll(wrapGrid), BorderLayout.CENTER);

        tengah.add(
                Tema.muted(
                        "Hijau = tersedia · Abu-abu = terjual · Pink = pilihanmu"
                ),
                BorderLayout.SOUTH
        );

        k.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        bawah.add(lblTerpilih, BorderLayout.WEST);
        bawah.add(btnLanjut, BorderLayout.EAST);

        k.add(bawah, BorderLayout.SOUTH);

        btnLanjut.addActionListener(e -> tampilCheckout());

        perbarui.run();

        hal.add(k, BorderLayout.CENTER);

        ganti(hal);
    }

    // =========================================================
    // LANGKAH 4: CHECKOUT
    // =========================================================

    private void tampilCheckout() {

        boolean bernomor = !kursiDipilih.isEmpty();

        JPanel hal = Tema.halaman();

        hal.add(
                kembali(
                        bernomor
                                ? this::tampilKursi
                                : this::tampilDetail
                ),
                BorderLayout.NORTH
        );

        Tema.Kartu k = new Tema.Kartu(
                new BorderLayout(0, 14)
        );

        k.add(
                Tema.label(
                        "Ringkasan Pesanan",
                        Tema.FONT_H2,
                        Tema.INK
                ),
                BorderLayout.NORTH
        );

        StringBuilder kursi = new StringBuilder();

        for (int id : kursiDipilih) {

            kursi.append(
                    kursi.length() > 0 ? ", " : ""
            ).append(
                    DataSeat.getInstance().cari(id).getNomor()
            );
        }

        JPanel ringkas = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        ringkas.setOpaque(false);

        baris(ringkas, "Event", eventDipilih.getNama());

        // Genre dan jenis tiket ditampilkan secara terpisah.
        baris(
                ringkas,
                "Genre",
                tiketDipilih.getKategori()
        );

        baris(
                ringkas,
                "Jenis tiket",
                tiketDipilih.getJenis()
        );

        baris(ringkas, "Jumlah", qty + " tiket");

        baris(
                ringkas,
                "Kursi",
                bernomor ? kursi.toString() : "Free seating"
        );

        baris(
                ringkas,
                "Harga satuan",
                Tema.rupiah(tiketDipilih.getHarga())
        );

        baris(
                ringkas,
                "Total pembayaran",
                Tema.rupiah(tiketDipilih.hitungTotal(qty))
        );

        k.add(ringkas, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setOpaque(false);

        JLabel hint = Tema.label(
                "<html>Pembayaran pada prototype ini disimulasikan. "
                + "Saat dikonfirmasi, transaksi langsung berstatus BERHASIL.</html>",
                new Font("SansSerif", Font.PLAIN, 12),
                new Color(0x657086)
        );

        hint.setOpaque(true);
        hint.setBackground(Tema.BG);
        hint.setBorder(new EmptyBorder(10, 12, 10, 12));

        bawah.add(hint, BorderLayout.NORTH);

        JButton btnKonfirmasi = Tema.teal(
                "Konfirmasi Pembelian"
        );

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        tombol.setOpaque(false);
        tombol.add(btnKonfirmasi);

        bawah.add(tombol, BorderLayout.SOUTH);

        k.add(bawah, BorderLayout.SOUTH);

        btnKonfirmasi.addActionListener(e -> prosesPembelian());

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(k, BorderLayout.NORTH);

        hal.add(pembungkus, BorderLayout.CENTER);

        ganti(hal);
    }

    private void baris(
            JPanel p,
            String label,
            String nilai
    ) {

        p.add(Tema.muted(label));
        p.add(Tema.label(nilai, Tema.FONT_BOLD, Tema.INK));
    }

    // =========================================================
    // PROSES PEMBELIAN
    // =========================================================

    private void prosesPembelian() {

        try {

            Transaksi trx = trxService.beli(
                    AuthService.getAktif(),
                    tiketDipilih,
                    qty,
                    kursiDipilih
            );

            kursiDipilih.clear();
            tiketDipilih = null;

            ETicket.tampilkan(this, trx, true);

            keTiketSaya.run();

        } catch (RuntimeException ex) {

            Tema.error(this, ex.getMessage());

            kursiDipilih.clear();

            tampilDetail();
        }
    }
}
