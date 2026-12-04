package gui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Pemuat gambar poster & spotlight dari folder "gambar/" (poster/ dan spotlight/).
 * Folder dicari relatif terhadap direktori kerja, lalu naik dari lokasi class (out/) ke folder project.
 * Hasil dimuat sekali lalu disimpan di cache (HashMap) supaya tidak membaca file berulang kali.
 */
public class Gambar {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> BLUR = new HashMap<>();
    private static final String[] EKSTENSI = {".jpg", ".jpeg", ".png"};
    private static File folder;

    private static final java.util.List<String> DICARI = new java.util.ArrayList<>();

    /** true jika folder gambar/ ditemukan. */
    public static boolean ditemukan() { return folderGambar().isDirectory(); }

    /** Pesan untuk ditampilkan bila folder gambar tidak ditemukan. */
    public static String pesanMasalah() {
        folderGambar();
        return "Folder gambar/ tidak ditemukan. Letakkan folder 'gambar' sejajar dengan folder src/ dan lib/. Dicari di: "
                + String.join(" ; ", DICARI);
    }

    /** Mencari folder gambar/ dari direktori kerja dan lokasi class, naik sampai 6 tingkat, termasuk satu tingkat subfolder. */
    private static File folderGambar() {
        if (folder != null) return folder;
        java.util.List<File> awal = new java.util.ArrayList<>();
        awal.add(new File(System.getProperty("user.dir", ".")).getAbsoluteFile());
        try {
            File lokasi = new File(Gambar.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            awal.add(lokasi.isFile() ? lokasi.getParentFile() : lokasi);
        } catch (Exception ignore) { }
        for (File mulai : awal) {
            File dir = mulai;
            for (int i = 0; i < 6 && dir != null; i++, dir = dir.getParentFile()) {
                File c = new File(dir, "gambar");
                DICARI.add(c.getPath());
                if (new File(c, "poster").isDirectory()) { folder = c; return folder; }
                File[] anak = dir.listFiles(File::isDirectory);      // mis. zip diekstrak jadi folder bersarang
                if (anak != null)
                    for (File a : anak) {
                        File c2 = new File(a, "gambar");
                        if (new File(c2, "poster").isDirectory()) { folder = c2; return folder; }
                    }
            }
        }
        System.err.println("[Gambar] " + pesanMasalah());
        folder = new File("gambar");
        return folder;
    }

    /** @param sub "poster" atau "spotlight"; @return gambar, atau null jika file tidak ada. */
    public static BufferedImage muat(String sub, String nama) {
        if (nama == null || nama.trim().isEmpty()) return null;
        String kunci = sub + "/" + nama;
        if (CACHE.containsKey(kunci)) return CACHE.get(kunci);
        BufferedImage hasil = null;
        for (String ext : EKSTENSI) {
            File f = new File(new File(folderGambar(), sub), nama + ext);
            if (f.isFile()) {
                try { hasil = ImageIO.read(f); } catch (Exception ignore) { }
                if (hasil != null) break;
            }
        }
        CACHE.put(kunci, hasil);
        return hasil;
    }

    public static BufferedImage poster(String nama) { return muat("poster", nama); }
    public static BufferedImage spotlight(String nama) { return muat("spotlight", nama); }

    /** Versi sangat kecil dari gambar; bila diperbesar kembali tampak seperti blur (untuk latar poster). */
    public static BufferedImage kecil(String kunci, BufferedImage src) {
        BufferedImage b = BLUR.get(kunci);
        if (b == null) {
            int w = 28, h = Math.max(4, Math.round(28f * src.getHeight() / src.getWidth()));
            b = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            BLUR.put(kunci, b);
        }
        return b;
    }

    private static void kualitas(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /** Menggambar gambar memenuhi kotak (dipotong di tepi, rasio tetap), opsional dengan sudut membulat. */
    public static void cover(Graphics2D g0, BufferedImage im, int x, int y, int w, int h, int radius) {
        Graphics2D g = (Graphics2D) g0.create();
        kualitas(g);
        if (radius > 0) g.clip(new RoundRectangle2D.Float(x, y, w, h, radius, radius));
        else g.clipRect(x, y, w, h);
        double skala = Math.max((double) w / im.getWidth(), (double) h / im.getHeight());
        int dw = (int) Math.ceil(im.getWidth() * skala), dh = (int) Math.ceil(im.getHeight() * skala);
        g.drawImage(im, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g.dispose();
    }

    /** Menggambar gambar utuh di dalam kotak (tidak dipotong), diletakkan di tengah. */
    public static void contain(Graphics2D g0, BufferedImage im, int x, int y, int w, int h) {
        Graphics2D g = (Graphics2D) g0.create();
        kualitas(g);
        double skala = Math.min((double) w / im.getWidth(), (double) h / im.getHeight());
        int dw = (int) Math.round(im.getWidth() * skala), dh = (int) Math.round(im.getHeight() * skala);
        g.drawImage(im, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g.dispose();
    }
}
