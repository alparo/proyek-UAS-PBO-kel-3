package gui;

import java.awt.*;
import javax.swing.JToggleButton;

/** Tombol filter berbentuk pil (Highlights / Trending / Latest). */
public class Pil extends JToggleButton {
    public Pil(String teks) {
        super(teks);
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18));
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1;
        boolean aktif = isSelected();
        g.setColor(aktif ? Tema.PINK_SOFT : Color.WHITE);
        g.fillRoundRect(0, 0, w, h, h, h);
        g.setColor(aktif ? Tema.PINK : new Color(0xC9CED8));
        g.setStroke(new BasicStroke(aktif ? 1.6f : 1f));
        g.drawRoundRect(0, 0, w, h, h, h);
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(aktif ? Tema.PINK : new Color(0x3B455A));
        g.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g.dispose();
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 38, fm.getHeight() + 18);
    }
}
