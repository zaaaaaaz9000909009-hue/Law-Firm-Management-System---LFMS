package lfms.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import lfms.model.Enums.*;

/** تصميم الجداول: ترويسة أنيقة، صفوف متناوبة، وشارات ملونة للحالات. */
public final class Tables {
    private Tables() { }

    /**
     * لونا (النص، الخلفية) للقيم التي تُعرض كشارة. يرجع null للقيم العادية.
     *
     * @param v القيمة
     * @return نتيجة العملية
     */
    public static Color[] statusColors(Object v) {
        if (v instanceof CaseStatus || v instanceof InvoiceStatus || v instanceof Decision) {
            switch (((Enum<?>) v).name()) {
                case "OPEN": case "PENDING":  return new Color[]{Theme.INFO, Theme.INFO_BG};
                case "WON": case "PAID": case "JUDGMENT": return new Color[]{Theme.SUCCESS, Theme.SUCCESS_BG};
                case "LOST": case "UNPAID":   return new Color[]{Theme.DANGER, Theme.DANGER_BG};
                case "SETTLED": case "PARTIAL": case "ADJOURNED": return new Color[]{Theme.WARNING, Theme.WARNING_BG};
                case "WITNESSES": return new Color[]{Theme.PURPLE, Theme.PURPLE_BG};
                default: return new Color[]{Theme.GRAY, Theme.GRAY_BG};
            }
        }
        if ("مفعّل".equals(v)) return new Color[]{Theme.SUCCESS, Theme.SUCCESS_BG};
        if ("معطّل".equals(v)) return new Color[]{Theme.GRAY, Theme.GRAY_BG};
        return null;
    }

    /**
     * ينشئ.
     *
     * @param m المعامل
     * @return نتيجة العملية
     */
    public static JTable create(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(46);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(Theme.DIVIDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(Theme.SELECT);
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFocusable(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new Header());
        t.getTableHeader().setPreferredSize(new Dimension(0, 44));
        t.setDefaultRenderer(Object.class, new Cell());
        t.applyComponentOrientation(UI.RTL);
        t.getTableHeader().applyComponentOrientation(UI.RTL);
        return t;
    }

    private static class Header extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setComponentOrientation(t.getComponentOrientation());
            setHorizontalAlignment(SwingConstants.LEADING);
            setFont(Theme.SMALL_BOLD);
            setForeground(Theme.LABEL);
            setBackground(new Color(0xF1F5F9));
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    private static class Cell extends DefaultTableCellRenderer {
        private final Pill pill = new Pill().asCellRenderer();

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            Color rowBg = sel ? Theme.SELECT : (r % 2 == 0 ? Color.WHITE : Theme.ZEBRA);
            Color[] st = statusColors(v);
            if (st != null) return pill.set(String.valueOf(v), st[0], st[1], rowBg);
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setComponentOrientation(t.getComponentOrientation());
            setHorizontalAlignment(SwingConstants.LEADING);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setBackground(rowBg);
            setForeground(Theme.TEXT);
            return this;
        }
    }
}
