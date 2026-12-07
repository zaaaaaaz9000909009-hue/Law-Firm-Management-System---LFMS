package lfms.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** رسم أعمدة بياني مرسوم بالكود (بدون مكتبات خارجية). */
public class BarChart extends JComponent {
    private String[] labels = new String[0];
    private double[] values = new double[0];
    private Color[] colors = new Color[0];

    /**
     * يضبط data.
     *
     * @param labels قيمة labels
     * @param values قيمة values
     * @param colors قيمة colors
     */
    public void setData(String[] labels, double[] values, Color[] colors) {
        this.labels = labels; this.values = values; this.colors = colors;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.g2(g0);
        int w = getWidth(), h = getHeight(), padT = 26, padB = 34, padS = 12;
        int ch = h - padT - padB;
        g.setFont(Theme.SMALL);
        FontMetrics fm = g.getFontMetrics();
        if (values.length == 0) {
            g.setColor(Theme.MUTED);
            String s = "لا توجد بيانات";
            g.drawString(s, (w - fm.stringWidth(s)) / 2, h / 2);
            g.dispose();
            return;
        }
        double max = 1;
        for (double v : values) max = Math.max(max, v);
        max = Math.ceil(max * 1.15);
        g.setColor(Theme.DIVIDER);
        for (int i = 0; i <= 4; i++) { int y = padT + ch - (int) (ch * i / 4.0); g.drawLine(padS, y, w - padS, y); }

        int n = values.length, slot = (w - 2 * padS) / n, bw = Math.max(18, Math.min(48, slot - 28));
        boolean ltr = getComponentOrientation().isLeftToRight();
        for (int i = 0; i < n; i++) {
            int sx = ltr ? padS + i * slot : w - padS - (i + 1) * slot;
            int bx = sx + (slot - bw) / 2, bh = (int) (ch * values[i] / max), by = padT + ch - bh;
            g.setColor(colors[i % colors.length]);
            g.fill(new RoundRectangle2D.Float(bx, by, bw, Math.max(bh, 3), 10, 10));
            g.setFont(Theme.SMALL_BOLD);
            g.setColor(Theme.TEXT);
            String v = String.valueOf((int) values[i]);
            g.drawString(v, bx + (bw - g.getFontMetrics().stringWidth(v)) / 2, by - 7);
            g.setFont(Theme.SMALL);
            g.setColor(Theme.MUTED);
            String l = labels[i];
            g.drawString(l, sx + (slot - g.getFontMetrics().stringWidth(l)) / 2, padT + ch + 22);
        }
        g.dispose();
    }
}
