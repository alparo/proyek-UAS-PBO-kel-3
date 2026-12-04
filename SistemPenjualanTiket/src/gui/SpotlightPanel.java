package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import model.Event;

/**
 * Carousel "Spotlight": banner konser yang bergeser otomatis dan halus (animasi easing),
 * slide tengah tampil penuh sedangkan slide kiri/kanan mengintip dan diredupkan.
 * - Timer otomatis: pindah ke slide berikutnya setiap {@link #JEDA_MS} (berhenti saat kursor di atas banner)
 * - Timer animasi (~60 fps): menggerakkan posisi dengan kurva easeInOutCubic
 * - Klik panah / titik untuk pindah manual, klik banner tengah untuk membuka event
 */
public class SpotlightPanel extends JPanel {
    private static final int JEDA_MS = 4500;      // lama tiap banner dibiarkan tampil
    private static final int DURASI_MS = 700;     // lama animasi geser
    private static final int GAP = 22;
    private static final int TINGGI = 290;
    private static final int AREA_SLIDE = 252;

    private final List<Event> event = new ArrayList<>();
    private final List<BufferedImage> gambar = new ArrayList<>();
    private final Consumer<Event> saatDipilih;

    private double posisi = 0;           // posisi kontinu (boleh pecahan saat animasi)
    private int target = 0;              // indeks tujuan (tidak dibungkus supaya putaran mulus)
    private double dari = 0;
    private long mulai;
    private boolean hover = false;
    private int hoverArah = 0;           // -1 panah kiri, 1 panah kanan

    private final Timer animasi = new Timer(15, e -> langkahAnimasi());
    private final Timer otomatis = new Timer(JEDA_MS, e -> { if (!hover) geser(1); });

    public SpotlightPanel(List<Event> semua, Consumer<Event> saatDipilih) {
        this.saatDipilih = saatDipilih;
        for (Event e : semua) {
            BufferedImage im = Gambar.spotlight(e.getSpotlight());
            if (im != null) { event.add(e); gambar.add(im); }
        }
        setOpaque(false);
        setPreferredSize(new Dimension(800, event.isEmpty() ? 0 : TINGGI));
        ToolTipManagerAktif.pasang(this);
        pasangMouse();
    }

    public boolean kosong() { return event.isEmpty(); }

    // ---------------- siklus hidup timer ----------------
    @Override public void addNotify() {
        super.addNotify();
        if (event.size() > 1) otomatis.start();
    }
    @Override public void removeNotify() {
        otomatis.stop();
        animasi.stop();
        super.removeNotify();
    }

    // ---------------- animasi ----------------
    private void geser(int arah) {
        if (event.size() < 2) return;
        dari = posisi;
        target += arah;
        mulai = System.currentTimeMillis();
        animasi.start();
        otomatis.restart();
    }

    private void keIndeks(int idx) {
        int n = event.size();
        int sekarang = ((target % n) + n) % n;
        int d = ((idx - sekarang) % n + n) % n;
        if (d > n / 2) d -= n;
        if (d == 0) return;
        dari = posisi;
        target += d;
        mulai = System.currentTimeMillis();
        animasi.start();
        otomatis.restart();
    }

    private void langkahAnimasi() {
        double t = Math.min(1.0, (System.currentTimeMillis() - mulai) / (double) DURASI_MS);
        double ease = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
        posisi = dari + (target - dari) * ease;
        if (t >= 1.0) { posisi = target; animasi.stop(); }
        repaint();
    }

    // ---------------- ukuran slide ----------------
    private int lebarSlide() {
        int maks = getWidth() - 150;
        return Math.max(200, Math.min((int) (AREA_SLIDE * 2.25), maks));
    }

    private Rectangle slideTengah() {
        int sw = lebarSlide();
        return new Rectangle((getWidth() - sw) / 2, 8, sw, AREA_SLIDE);
    }

    // ---------------- gambar ----------------
    @Override protected void paintComponent(Graphics g0) {
        if (event.isEmpty()) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int n = event.size(), W = getWidth();
        int sw = lebarSlide(), sh = AREA_SLIDE, y = 8;
        int jarak = sw + GAP;
        int dasar = (int) Math.floor(posisi);

        for (int k = dasar - 2; k <= dasar + 3; k++) {
            double cx = W / 2.0 + (k - posisi) * jarak;
            int x = (int) Math.round(cx - sw / 2.0);
            if (x > W || x + sw < 0) continue;
            int idx = ((k % n) + n) % n;
            Gambar.cover(g, gambar.get(idx), x, y, sw, sh, 26);
            double jauh = Math.min(1.0, Math.abs(k - posisi));
            if (jauh > 0.01) {
                g.setColor(new Color(255, 255, 255, (int) (jauh * 150)));
                g.fillRoundRect(x, y, sw, sh, 26, 26);
            }
        }
        panah(g, 34, y + sh / 2, -1);
        panah(g, W - 34, y + sh / 2, 1);

        // titik indikator
        int aktif = (((int) Math.round(posisi) % n) + n) % n;
        int lebarTotal = n * 14;
        int dx = (W - lebarTotal) / 2 + 3;
        for (int i = 0; i < n; i++) {
            boolean a = i == aktif;
            g.setColor(a ? Tema.PINK : new Color(0xC9CED8));
            int d = a ? 11 : 7;
            g.fill(new Ellipse2D.Float(dx + i * 14 + (11 - d) / 2f, y + sh + 20 + (11 - d) / 2f, d, d));
        }
        g.dispose();
    }

    private void panah(Graphics2D g, int cx, int cy, int arah) {
        if (event.size() < 2) return;
        int r = 22;
        g.setColor(new Color(0, 0, 0, 28));
        g.fillOval(cx - r, cy - r + 2, 2 * r, 2 * r);
        g.setColor(hoverArah == arah ? new Color(0xFFF0F4) : Color.WHITE);
        g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
        g.setColor(new Color(0x1F3C88));
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int s = 6 * arah;
        g.drawLine(cx - s / 2, cy - 8, cx + s / 2, cy);
        g.drawLine(cx + s / 2, cy, cx - s / 2, cy + 8);
    }

    // ---------------- mouse ----------------
    private int arahPanah(Point p) {
        int cy = 8 + AREA_SLIDE / 2;
        if (p.distance(34, cy) <= 24) return -1;
        if (p.distance(getWidth() - 34, cy) <= 24) return 1;
        return 0;
    }

    private void pasangMouse() {
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; }
            @Override public void mouseExited(MouseEvent e) { hover = false; hoverArah = 0; repaint(); }
            @Override public void mouseMoved(MouseEvent e) {
                int a = arahPanah(e.getPoint());
                boolean tangan = a != 0 || slideTengah().contains(e.getPoint()) || titikDiKlik(e.getPoint()) >= 0;
                setCursor(Cursor.getPredefinedCursor(tangan ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                if (a != hoverArah) { hoverArah = a; repaint(); }
            }
            @Override public void mouseClicked(MouseEvent e) {
                int a = arahPanah(e.getPoint());
                if (a != 0) { geser(a); return; }
                int t = titikDiKlik(e.getPoint());
                if (t >= 0) { keIndeks(t); return; }
                Point p = e.getPoint();
                int n = event.size();
                lebarSlide();
                int idxTengah = (((int) Math.round(posisi) % n) + n) % n;
                if (slideTengah().contains(p) && Math.abs(posisi - Math.round(posisi)) < 0.2) {
                    saatDipilih.accept(event.get(idxTengah));
                } else if (p.y < 8 + AREA_SLIDE) {
                    geser(p.x < getWidth() / 2 ? -1 : 1);       // klik banner yang mengintip -> geser ke sana
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private int titikDiKlik(Point p) {
        int n = event.size();
        int dx = (getWidth() - n * 14) / 2 + 3, cy = 8 + AREA_SLIDE + 20 + 5;
        for (int i = 0; i < n; i++)
            if (p.distance(dx + i * 14 + 5.5, cy) <= 8) return i;
        return -1;
    }

    @Override public String getToolTipText(MouseEvent e) {
        if (event.isEmpty() || !slideTengah().contains(e.getPoint())) return null;
        int n = event.size();
        return event.get((((int) Math.round(posisi) % n) + n) % n).getNama() + " — klik untuk lihat tiket";
    }

    /** Membungkus pendaftaran tooltip supaya getToolTipText dipanggil. */
    private static class ToolTipManagerAktif {
        static void pasang(JPanel p) { javax.swing.ToolTipManager.sharedInstance().registerComponent(p); }
    }
}