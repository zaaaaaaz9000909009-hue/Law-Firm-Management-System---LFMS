package lfms.ui;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

/** إطار مدوّر للحقول: يتحول لونه إلى الأزرق عند التركيز. */
public class RoundedBorder implements Border {
    private final int arc, v, h;

    /**
     * ينشئ كائن RoundedBorder.
     *
     * @param arc قيمة arc
     * @param v القيمة
     * @param h الارتفاع
     */
    public RoundedBorder(int arc, int v, int h) { this.arc = arc; this.v = v; this.h = h; }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int hh) {
        Graphics2D g2 = Theme.g2(g);
        Area corners = new Area(new Rectangle(x, y, w, hh));
        corners.subtract(new Area(new RoundRectangle2D.Float(x, y, w - 1, hh - 1, arc, arc)));
        g2.setColor(Color.WHITE);
        g2.fill(corners);
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        boolean focus = owner != null && SwingUtilities.isDescendingFrom(owner, c);
        g2.setColor(!c.isEnabled() ? Theme.BORDER : focus ? Theme.PRIMARY : Theme.BORDER_DARK);
        g2.setStroke(new BasicStroke(focus ? 1.8f : 1f));
        g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1.5f, hh - 1.5f, arc, arc));
        g2.dispose();
    }

    @Override public Insets getBorderInsets(Component c) { return new Insets(v, h, v, h); }
    @Override public boolean isBorderOpaque() { return false; }
}
