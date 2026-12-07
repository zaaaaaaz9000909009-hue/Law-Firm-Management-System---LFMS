package lfms.ui;

import java.awt.*;
import javax.swing.JComponent;

/** شارة ملونة مدوّرة (Badge) لعرض الحالات مثل: جارية / مكسوبة / مسددة. */
public class Pill extends JComponent {
    private String text = "";
    private Color fg = Theme.GRAY, bg = Theme.GRAY_BG, rowBg = Color.WHITE;

    /**
     * ينشئ كائن Pill.
     */
    public Pill() { setOpaque(false); }
    /**
     * ينشئ كائن Pill.
     *
     * @param text النص
     * @param fg قيمة fg
     * @param bg قيمة bg
     */
    public Pill(String text, Color fg, Color bg) { this(); set(text, fg, bg, null); }

    /**
     * يضبط.
     *
     * @param text النص
     * @param fg قيمة fg
     * @param bg قيمة bg
     * @param rowBg قيمة rowBg
     * @return نتيجة العملية
     */
    public Pill set(String text, Color fg, Color bg, Color rowBg) {
        this.text = text; this.fg = fg; this.bg = bg;
        if (rowBg != null) this.rowBg = rowBg;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.SMALL_BOLD);
        return new Dimension(fm.stringWidth(text) + 26, 26);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        if (rowBg != null && isOpaqueRow) { g2.setColor(rowBg); g2.fillRect(0, 0, getWidth(), getHeight()); }
        g2.setFont(Theme.SMALL_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        int w = Math.min(getWidth(), fm.stringWidth(text) + 26), h = 24;
        int x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, h, h, h);
        g2.setColor(fg);
        g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    private boolean isOpaqueRow = false;
    /**
     * عند استخدامه كـ Renderer في جدول يملأ خلفية الصف
     *
     * @return نتيجة العملية
     */
    public Pill asCellRenderer() { isOpaqueRow = true; return this; }
}
