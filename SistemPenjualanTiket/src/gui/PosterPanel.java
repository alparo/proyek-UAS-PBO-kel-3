package gui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import model.Event;

/**
 * Menampilkan poster/foto konser. Poster ditampilkan utuh (tidak terpotong) di atas latar
 * dari gambar yang sama yang diburamkan, sehingga poster portrait maupun landscape tetap rapi.
 * Jika file gambar tidak ada, dipakai latar gradasi dengan nama event.
 */
public class PosterPanel extends JPanel {
    private final Event event;
    private final BufferedImage gambar;
    private final String badge;

    public PosterPanel(Event event, int tinggi, String badge) {
        this.event = event;
        this.badge = badge;
        this.gambar = Gambar.poster(event.getPoster());
        setOpaque(false);
        setPreferredSize(new Dimension(100, tinggi));
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (gambar == null) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x171D38), w, h, new Color(0xA72557)));
            g.fillRect(0, 0, w, h);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(event.getNama(), Math.max(10, (w - fm.stringWidth(event.getNama())) / 2), h / 2);
        } else {
            Gambar.cover(g, Gambar.kecil(event.getPoster(), gambar), 0, 0, w, h, 0);
            g.setColor(new Color(0, 0, 0, 70));
            g.fillRect(0, 0, w, h);
            Gambar.contain(g, gambar, 0, 0, w, h);
        }
        if (badge != null) {
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int bw = fm.stringWidth(badge) + 18;
            g.setColor(new Color(255, 255, 255, 235));
            g.fillRoundRect(10, 10, bw, 22, 22, 22);
            g.setColor(Tema.PINK);
            g.drawString(badge, 19, 25);
        }
        g.dispose();
    }
}
