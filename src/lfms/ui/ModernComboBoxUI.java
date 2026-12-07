package lfms.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** قائمة منسدلة بإطار مدوّر وسهم بسيط. */
public class ModernComboBoxUI extends BasicComboBoxUI {
    /**
     * ينشئ ui.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public static ComponentUI createUI(JComponent c) { return new ModernComboBoxUI(); }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        comboBox.setBorder(new RoundedBorder(10, 3, 8));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(Theme.TEXT);
        comboBox.setRenderer(new Rend());
    }

    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton() {
            @Override public void paint(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(Theme.MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2, cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                g2.dispose();
            }
        };
        b.setBorder(null);
        b.setFocusable(false);
        b.setContentAreaFilled(false);
        b.setPreferredSize(new Dimension(24, 24));
        return b;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean hasFocus) {
        g.setColor(Color.WHITE);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected ComboPopup createPopup() {
        return new BasicComboPopup(comboBox) {
            @Override protected void configurePopup() {
                super.configurePopup();
                setBorder(new LineBorder(Theme.BORDER_DARK));
            }
        };
    }

    private static class Rend extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object v, int i, boolean sel, boolean foc) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, v == null ? "" : v, i, sel, false);
            l.setBorder(new EmptyBorder(6, 10, 6, 10));
            l.setComponentOrientation(list.getComponentOrientation());
            l.setHorizontalAlignment(SwingConstants.LEADING);
            l.setOpaque(true);
            l.setForeground(Theme.TEXT);
            l.setBackground(i >= 0 && sel ? Theme.SELECT : Color.WHITE);
            return l;
        }
    }
}
