package lfms.ui;

import java.awt.*;
import javax.swing.*;

/** بطاقة إحصائية: أيقونة ملونة + رقم كبير + وصف. */
public class StatCard extends Card {
    private final JLabel value = new JLabel("0");

    /**
     * ينشئ كائن StatCard.
     *
     * @param caption قيمة caption
     * @param icon اسم الأيقونة
     * @param accent قيمة accent
     * @param soft قيمة soft
     */
    public StatCard(String caption, String icon, Color accent, Color soft) {
        super(new BorderLayout(14, 0), 14);
        JComponent bubble = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(54, 54); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(soft);
                g2.fillRoundRect(0, 0, 54, 54, 18, 18);
                Icons.paint(icon, g2, 15, 15, 24, accent);
                g2.dispose();
            }
        };
        JPanel bw = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        bw.setOpaque(false);
        bw.add(bubble);
        value.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 24));
        value.setForeground(Theme.NAVY);
        JLabel cap = new JLabel(caption);
        cap.setFont(Theme.SMALL);
        cap.setForeground(Theme.MUTED);
        JPanel t = new JPanel(new GridLayout(2, 1, 0, 0));
        t.setOpaque(false);
        t.add(value);
        t.add(cap);
        add(bw, BorderLayout.LINE_START);
        add(t, BorderLayout.CENTER);
    }

    /**
     * يضبط value.
     *
     * @param v القيمة
     */
    public void setValue(String v) { value.setText(v); }
}
