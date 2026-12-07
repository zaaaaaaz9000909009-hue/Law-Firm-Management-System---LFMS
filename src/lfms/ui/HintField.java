package lfms.ui;

import java.awt.*;
import javax.swing.JTextField;

/** حقل بحث يعرض نصاً إرشادياً باهتاً وأيقونة بحث. */
public class HintField extends JTextField {
    private final String hint;

    /**
     * ينشئ كائن HintField.
     *
     * @param hint قيمة hint
     * @param cols أسماء الأعمدة
     */
    public HintField(String hint, int cols) {
        super(cols);
        this.hint = hint;
        setBorder(new RoundedBorder(12, 7, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.g2(g);
        boolean ltr = getComponentOrientation().isLeftToRight();
        Icons.paint("search", g2, ltr ? 12 : getWidth() - 30, (getHeight() - 18) / 2.0, 18, Theme.MUTED);
        if (getText().isEmpty()) {
            g2.setFont(Theme.FONT);
            g2.setColor(new Color(0x94A3B8));
            FontMetrics fm = g2.getFontMetrics();
            int x = ltr ? 38 : getWidth() - 38 - fm.stringWidth(hint);
            g2.drawString(hint, x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
