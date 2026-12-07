package lfms.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** بطاقة بيضاء مدوّرة بظل ناعم: الوحدة البصرية الأساسية في كل الشاشات. */
public class Card extends JPanel {
    public static final int SH = 6, ARC = 18;

    /**
     * ينشئ كائن Card.
     *
     * @param lm قيمة lm
     * @param pad قيمة pad
     */
    public Card(LayoutManager lm, int pad) {
        super(lm);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(SH + pad, SH + pad, SH + pad, SH + pad));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth() - 2 * SH, h = getHeight() - 2 * SH;
        Theme.shadow(g2, SH, SH, w, h, ARC, SH);
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(SH, SH, w, h, ARC, ARC);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(SH, SH, w - 1, h - 1, ARC, ARC);
        g2.dispose();
    }

    /** قص المحتوى بحواف البطاقة المدوّرة */
    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(new RoundRectangle2D.Float(SH, SH, getWidth() - 2 * SH, getHeight() - 2 * SH, ARC, ARC));
        super.paintChildren(g2);
        g2.dispose();
    }
}
