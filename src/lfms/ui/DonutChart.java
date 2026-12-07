package lfms.ui;

import java.awt.*;
import java.awt.geom.Arc2D;
import javax.swing.JComponent;

/** رسم دائري (Donut) مع مفتاح الألوان على الجانب. */
public class DonutChart extends JComponent {
    private String[] labels = new String[0];
    private double[] values = new double[0];
    private Color[] colors = new Color[0];
    private String caption = "قضية";

    /**
     * يضبط data.
     *
     * @param labels قيمة labels
     * @param values قيمة values
     * @param colors قيمة colors
     * @param caption قيمة caption
     */
    public void setData(String[] labels, double[] values, Color[] colors, String caption) {
        this.labels = labels; this.values = values; this.colors = colors; this.caption = caption;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.g2(g0);
        int w = getWidth(), h = getHeight();
        int d = Math.min(h - 16, (int) (w * 0.5)), sw = Math.max(16, d / 7);
        boolean ltr = getComponentOrientation().isLeftToRight();
        int rx = ltr ? 10 : w - 10 - d, ry = (h - d) / 2;
        double total = 0;
        for (double v : values) total += v;

        g.setStroke(new BasicStroke(sw, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        g.setColor(new Color(0xEEF2F7));
        g.drawOval(rx + sw / 2, ry + sw / 2, d - sw, d - sw);
        double start = 90;
        if (total > 0) {
            for (int i = 0; i < values.length; i++) {
                double ext = 360 * values[i] / total;
                g.setColor(colors[i % colors.length]);
                g.draw(new Arc2D.Double(rx + sw / 2.0, ry + sw / 2.0, d - sw, d - sw, start - 1, -(ext - 2.5), Arc2D.OPEN));
                start -= ext;
            }
        }
        g.setStroke(new BasicStroke(1f));
        g.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 26));
        FontMetrics fm = g.getFontMetrics();
        String t = String.valueOf((int) total);
        g.setColor(Theme.NAVY);
        g.drawString(t, rx + (d - fm.stringWidth(t)) / 2, ry + d / 2 + 4);
        g.setFont(Theme.SMALL);
        g.setColor(Theme.MUTED);
        fm = g.getFontMetrics();
        g.drawString(caption, rx + (d - fm.stringWidth(caption)) / 2, ry + d / 2 + 22);

        // مفتاح الألوان
        int lx = ltr ? rx + d + 22 : 12, lw = w - d - 44;
        int rowH = 26, y0 = (h - rowH * values.length) / 2 + 17;
        for (int i = 0; i < values.length; i++) {
            int y = y0 + i * rowH;
            g.setFont(Theme.FONT);
            fm = g.getFontMetrics();
            String v = String.valueOf((int) values[i]);
            g.setColor(colors[i % colors.length]);
            int dotX = ltr ? lx : lx + lw - 10;
            g.fillOval(dotX, y - 10, 10, 10);
            g.setColor(Theme.TEXT);
            g.drawString(labels[i], ltr ? lx + 18 : lx + lw - 18 - fm.stringWidth(labels[i]), y);
            g.setFont(Theme.SMALL_BOLD);
            g.setColor(Theme.MUTED);
            g.drawString(v, ltr ? lx + lw - g.getFontMetrics().stringWidth(v) : lx, y);
        }
        g.dispose();
    }
}
