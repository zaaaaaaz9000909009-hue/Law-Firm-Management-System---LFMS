package lfms.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** شريط تمرير رفيع حديث. */
public class ModernScrollBarUI extends BasicScrollBarUI {
    /**
     * ينشئ ui.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public static ComponentUI createUI(JComponent c) { return new ModernScrollBarUI(); }

    private JButton zero() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override protected void installDefaults() {
        super.installDefaults();
        scrollbar.setOpaque(false);   // مسار شفاف بدل الرمادي القديم
    }

    @Override protected JButton createDecreaseButton(int o) { return zero(); }
    @Override protected JButton createIncreaseButton(int o) { return zero(); }
    @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(11, 11); }
    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = Theme.g2(g);
        g2.setColor(isThumbRollover() || isDragging ? new Color(0x94A3B8) : new Color(0xCBD5E1));
        g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
        g2.dispose();
    }
}
