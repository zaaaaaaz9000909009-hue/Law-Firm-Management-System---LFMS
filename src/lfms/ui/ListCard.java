package lfms.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;

/** بطاقة قائمة: عنوان + صفوف (نص رئيسي + نص ثانوي) بنقطة ملونة. */
public class ListCard extends Card {
    private final JPanel body = new JPanel();

    /**
     * ينشئ كائن ListCard.
     *
     * @param title العنوان
     */
    public ListCard(String title) {
        super(new BorderLayout(0, 8), 14);
        JLabel t = new JLabel(title);
        t.setFont(Theme.H2);
        t.setForeground(Theme.NAVY);
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        add(t, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    /**
     * rows: كل عنصر {النص الرئيسي، النص الثانوي}
     *
     * @param rows الصفوف
     * @param dotColor قيمة dotColor
     * @param emptyText قيمة emptyText
     */
    public void setRows(List<String[]> rows, Color dotColor, String emptyText) {
        body.removeAll();
        if (rows.isEmpty()) {
            JLabel e = new JLabel(emptyText);
            e.setFont(Theme.FONT);
            e.setForeground(Theme.MUTED);
            e.setBorder(BorderFactory.createEmptyBorder(18, 4, 0, 4));
            body.add(e);
        }
        int n = 0;
        for (String[] r : rows) {
            if (n++ >= 5) break;
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
                    BorderFactory.createEmptyBorder(8, 2, 8, 2)));
            JComponent dot = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(10, 10); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.g2(g);
                    g2.setColor(dotColor);
                    g2.fillOval(0, getHeight() / 2 - 5, 10, 10);
                    g2.dispose();
                }
            };
            JLabel a = new JLabel(r[0]);
            a.setFont(Theme.BOLD);
            a.setForeground(Theme.TEXT);
            JLabel b = new JLabel(r.length > 1 ? r[1] : " ");
            b.setFont(Theme.SMALL);
            b.setForeground(Theme.MUTED);
            JPanel tx = new JPanel(new GridLayout(2, 1, 0, 1));
            tx.setOpaque(false);
            tx.add(a);
            tx.add(b);
            row.add(dot, BorderLayout.LINE_START);
            row.add(tx, BorderLayout.CENTER);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            body.add(row);
        }
        body.add(Box.createVerticalGlue());
        body.applyComponentOrientation(UI.RTL);
        body.revalidate();
        body.repaint();
    }
}
