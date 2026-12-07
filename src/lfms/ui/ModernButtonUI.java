package lfms.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * شكل الأزرار الحديث. نوع الزر يُحدَّد بخاصية "style":
 * primary / gold / danger / secondary (الافتراضي) / ghost / light.
 */
public class ModernButtonUI extends BasicButtonUI {
    /**
     * ينشئ ui.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public static ComponentUI createUI(JComponent c) { return new ModernButtonUI(); }

    private static boolean plain(AbstractButton b) { return b.getClass() == JButton.class; }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        if (!plain(b)) return;
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(Theme.BOLD);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        if (plain((AbstractButton) c)) d.height = Math.max(d.height, 38);
        return d;
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        if (!plain(b)) { super.paint(g, c); return; }
        Graphics2D g2 = Theme.g2(g);
        String style = (String) c.getClientProperty("style");
        if (style == null) style = "secondary";
        ButtonModel m = b.getModel();
        boolean en = b.isEnabled(), hover = en && m.isRollover(), down = en && m.isPressed();
        Color bg, fg, line = null;
        switch (style) {
            case "primary": bg = down ? Theme.PRIMARY_DARK : hover ? Theme.PRIMARY_HOVER : Theme.PRIMARY; fg = Color.WHITE; break;
            case "gold":    bg = down ? Theme.GOLD_DARK : hover ? Theme.GOLD_HOVER : Theme.GOLD; fg = Theme.NAVY_DARK; break;
            case "danger":  bg = down ? new Color(0xB91C1C) : hover ? new Color(0xEF4444) : Theme.DANGER; fg = Color.WHITE; break;
            case "ghost":   bg = hover ? new Color(0xEAEFF6) : null; fg = Theme.MUTED; break;
            case "light":   bg = Theme.alpha(Color.WHITE, hover ? 45 : 18); fg = Color.WHITE; line = Theme.alpha(Color.WHITE, 90); break;
            default:        bg = down ? new Color(0xE2E8F0) : hover ? new Color(0xF1F5F9) : Color.WHITE; fg = Theme.TEXT; line = Theme.BORDER_DARK;
        }
        if (!en) { bg = new Color(0xF1F5F9); fg = new Color(0x94A3B8); line = null; }
        int w = c.getWidth(), h = c.getHeight();
        if (bg != null) { g2.setColor(bg); g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12); }
        if (line != null) { g2.setColor(line); g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12); }
        g2.setFont(c.getFont());
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        String t = b.getText() == null ? "" : b.getText();
        g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
