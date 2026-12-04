package gui;

import collection.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import model.*;
import model.Event;

/**
 * E-Ticket hasil pembelian: detail konser (nama, lokasi, hari & tanggal, gate, kursi), poster,
 * QR Code, serta nama pemesan dan kode tagihan. Bisa ditampilkan dalam dialog dan disimpan sebagai PNG.
 */
public class ETicket extends JPanel {
    private final String kodeTiket;

    public ETicket(Transaksi t) {
        super(new BorderLayout(0, 14));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        DetailTransaksi det = t.getDetail().get(0);
        Event ev = DataEvent.getInstance().cari(det.getEventId());
        Tiket tiket = DataTiket.getInstance().cari(det.getTiketId());
        Zona zona = tiket == null ? null : DataZona.getInstance().cari(tiket.getZonaId());
        User pembeli = DataUser.getInstance().cari(t.getUserId());
        String kursi = daftarKursi(det);
        boolean bernomor = !kursi.isEmpty();
        kodeTiket = kodeTiket(t.getKode());

        // ---------- header ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Tema.label("<html><span style='color:#E73569'>◆</span> KonserKu</html>",
                new Font("SansSerif", Font.BOLD, 24), Tema.NAVY), BorderLayout.WEST);
        header.add(Tema.label("E-TICKET", new Font("SansSerif", Font.BOLD, 12), Tema.MUTED), BorderLayout.EAST);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        // ---------- kotak 1: info konser + poster ----------
        JPanel kotak1 = new JPanel(new BorderLayout(18, 0));
        kotak1.setBackground(Color.WHITE);
        kotak1.setBorder(new CompoundBorder(new LineBorder(new Color(0xCFD4DE), 1, true), new EmptyBorder(16, 18, 16, 18)));

        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.weightx = 1; gc.anchor = GridBagConstraints.NORTHWEST; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 10, 0);
        String nama = ev == null ? "-" : ev.getNama();
        gc.gridy = 0;
        kiri.add(Tema.label("<html><div style='width:250px'>" + nama + "</div></html>", new Font("SansSerif", Font.BOLD, 19), Tema.INK), gc);
        String tgl = ev == null ? "-" : Tema.hariLengkap(ev.getTanggal())
                + (ev.getTanggalSelesai() != null && !ev.getTanggalSelesai().toLocalDate().equals(ev.getTanggal().toLocalDate())
                    ? "  s/d  " + Tema.hariLengkap(ev.getTanggalSelesai()) : "");
        String[][] baris = {
            {"Lokasi", ev == null ? "-" : ev.getLokasi()},
            {"Hari, Tanggal", tgl},
            {"Waktu", ev == null ? "-" : Tema.jam(ev.getTanggal())},
            {"Gate", (zona == null ? "-" : zona.getNama()) + " Gate"},
            {"Row / Seat", bernomor ? "Row A  /  Seat " + kursi : "Row -  /  Seat -  (Free seating)"},
        };
        int y = 1;
        for (String[] b : baris) {
            gc.gridy = y++;
            gc.insets = new Insets(0, 0, 6, 0);
            kiri.add(Tema.label("<html><div style='width:260px'><span style='color:#788196'>" + b[0]
                    + "</span><br><b>" + b[1] + "</b></div></html>", Tema.FONT, Tema.INK), gc);
        }
        gc.gridy = y; gc.weighty = 1;
        kiri.add(Box.createVerticalGlue(), gc);
        kotak1.add(kiri, BorderLayout.CENTER);

        if (ev != null) {
            PosterPanel poster = new PosterPanel(ev, 250, null);
            poster.setPreferredSize(new Dimension(200, 250));
            poster.setBorder(new LineBorder(new Color(0xCFD4DE)));
            kotak1.add(poster, BorderLayout.EAST);
        }
        kotak1.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(kotak1);
        isi.add(Box.createVerticalStrut(16));

        // ---------- judul detail pemesanan ----------
        JLabel dp = Tema.label("<html><b>Detail Pemesanan</b> &nbsp;<span style='color:#788196'>| Order Detail</span></html>",
                new Font("SansSerif", Font.PLAIN, 14), Tema.INK);
        dp.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(dp);
        isi.add(Box.createVerticalStrut(8));

        // ---------- kotak 2: kategori + QR | data pemesan ----------
        JPanel kotak2 = new JPanel(new GridLayout(1, 2, 14, 0));
        kotak2.setOpaque(false);

        JPanel kartuQr = new JPanel(new BorderLayout(0, 8));
        kartuQr.setBackground(Color.WHITE);
        kartuQr.setBorder(new CompoundBorder(new LineBorder(new Color(0xCFD4DE), 1, true), new EmptyBorder(14, 16, 14, 16)));
        String kat = tiket == null ? "-" : tiket.getKategori();
        kartuQr.add(Tema.label("<html><div style='width:190px'>" + kat + " — " + (bernomor ? "Numbered Seat" : "Free Seating")
                + "</div></html>", Tema.FONT_BOLD, Tema.INK), BorderLayout.NORTH);
        String payload = "KONSERKU|" + t.getKode() + "|" + kodeTiket + "|E" + det.getEventId() + "|"
                + (bernomor ? kursi.replace(" ", "") : "FS" + det.getQty()) + "|"
                + (pembeli == null ? "-" : pembeli.getNama());
        BufferedImage qr = QrCode.dari(payload).gambar(5, 2);
        JLabel lblQr = new JLabel(new ImageIcon(qr));
        lblQr.setHorizontalAlignment(SwingConstants.LEFT);
        kartuQr.add(lblQr, BorderLayout.CENTER);
        kartuQr.add(Tema.label(kodeTiket, new Font("Monospaced", Font.BOLD, 16), Tema.INK), BorderLayout.SOUTH);
        kotak2.add(kartuQr);

        JPanel kartuPemesan = new JPanel(new GridBagLayout());
        kartuPemesan.setBackground(Color.WHITE);
        kartuPemesan.setBorder(new CompoundBorder(new LineBorder(new Color(0xCFD4DE), 1, true), new EmptyBorder(14, 16, 14, 16)));
        String[][] data = {
            {"Nama Pemesan / Order's Name", pembeli == null ? "-" : pembeli.getNama()},
            {"Kode Tagihan / Invoice Code", t.getKode()},
            {"Jumlah Tiket / Quantity", det.getQty() + " tiket"},
            {"Total Pembayaran", Tema.rupiah(t.getTotal())},
            {"Tanggal Pembelian", Tema.tanggal(t.getTanggal())},
            {"Status", t.getStatus().name()},
        };
        GridBagConstraints g2 = new GridBagConstraints();
        g2.gridx = 0; g2.weightx = 1; g2.anchor = GridBagConstraints.NORTHWEST; g2.fill = GridBagConstraints.HORIZONTAL;
        g2.insets = new Insets(0, 0, 7, 0);
        int r = 0;
        for (String[] d : data) {
            g2.gridy = r++;
            kartuPemesan.add(Tema.label("<html><div style='width:210px'><span style='color:#788196'>" + d[0]
                    + "</span><br><b>" + d[1] + "</b></div></html>", Tema.FONT, Tema.INK), g2);
        }
        g2.gridy = r; g2.weighty = 1;
        kartuPemesan.add(Box.createVerticalGlue(), g2);
        kotak2.add(kartuPemesan);
        kotak2.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(kotak2);
        isi.add(Box.createVerticalStrut(12));

        JLabel catatan = Tema.label("<html>Tunjukkan QR Code ini di pintu masuk. Satu kode berlaku untuk seluruh tiket pada pesanan ini.</html>",
                new Font("SansSerif", Font.PLAIN, 11), Tema.MUTED);
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(catatan);

        add(header, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public String getKodeTiket() { return kodeTiket; }

    private static String daftarKursi(DetailTransaksi d) {
        StringBuilder sb = new StringBuilder();
        for (int id : d.getSeatIds()) {
            Seat s = DataSeat.getInstance().cari(id);
            if (s != null) sb.append(sb.length() > 0 ? ", " : "").append(s.getNomor());
        }
        return sb.toString();
    }

    /** Kode tiket 8 karakter (A-Z, 2-7) yang diturunkan dari kode transaksi dengan SHA-256. */
    static String kodeTiket(String kodeTransaksi) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(("KONSERKU" + kodeTransaksi).getBytes(StandardCharsets.UTF_8));
            String abjad = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) sb.append(abjad.charAt((h[i] & 0xFF) % 32));
            return sb.toString();
        } catch (Exception e) {
            return kodeTransaksi.replace("-", "");
        }
    }

    /** Menggambar e-ticket menjadi gambar PNG (ukuran sesuai tampilan sekarang). */
    public BufferedImage keGambar() {
        int w = Math.max(getWidth(), getPreferredSize().width), h = Math.max(getHeight(), getPreferredSize().height);
        setSize(w, h);
        layoutPohon(this);
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        printAll(g);
        g.dispose();
        return im;
    }

    private static void layoutPohon(Container c) {
        c.doLayout();
        for (Component k : c.getComponents()) if (k instanceof Container) layoutPohon((Container) k);
    }

    // ---------------- dialog ----------------
    /** Menampilkan e-ticket dalam dialog modal. */
    public static void tampilkan(Component induk, Transaksi t, boolean baruDibeli) {
        Window w = induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        JDialog dlg = new JDialog(w, baruDibeli ? "Pembelian Berhasil — E-Ticket" : "E-Ticket " + t.getKode(),
                Dialog.ModalityType.APPLICATION_MODAL);
        ETicket tiket = new ETicket(t);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.BG);
        if (baruDibeli) {
            JLabel ok = Tema.label("Pembelian berhasil! Kode transaksi: " + t.getKode() + ". Tiket tersimpan di menu Tiket Saya.",
                    Tema.FONT_BOLD, Tema.TEAL);
            ok.setBorder(new EmptyBorder(10, 16, 6, 16));
            isi.add(ok, BorderLayout.NORTH);
        }
        JScrollPane sp = Tema.scroll(tiket);
        sp.setBorder(new EmptyBorder(8, 16, 8, 16));
        isi.add(sp, BorderLayout.CENTER);

        JButton simpan = Tema.teal("Simpan Gambar (PNG)");
        JButton tutup = Tema.utama("Tutup");
        simpan.addActionListener(e -> simpanPng(dlg, tiket, t));
        tutup.addActionListener(e -> dlg.dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bawah.setBackground(Tema.BG);
        bawah.add(simpan);
        bawah.add(tutup);
        isi.add(bawah, BorderLayout.SOUTH);

        dlg.setContentPane(isi);
        dlg.setSize(700, Math.min(820, Toolkit.getDefaultToolkit().getScreenSize().height - 60));
        dlg.setLocationRelativeTo(w);
        dlg.setVisible(true);
    }

    private static void simpanPng(Component induk, ETicket tiket, Transaksi t) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("E-Ticket-" + t.getKode() + ".png"));
        if (fc.showSaveDialog(induk) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) f = new File(f.getPath() + ".png");
        try {
            ImageIO.write(tiket.keGambar(), "png", f);
            Tema.info(induk, "E-Ticket disimpan di:\n" + f.getAbsolutePath());
        } catch (Exception ex) {
            Tema.error(induk, "Gagal menyimpan gambar: " + ex.getMessage());
        }
    }
}
