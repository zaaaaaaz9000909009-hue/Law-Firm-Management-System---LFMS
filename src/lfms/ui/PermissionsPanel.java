package lfms.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import lfms.exception.LfmsException;
import lfms.model.Permission;
import lfms.model.Permissions;
import lfms.model.Role;
import lfms.service.PermissionService;

/** التحكم بالصلاحيات: مصفوفة (صلاحية × دور) يعدّلها المدير بالنقر على المربعات ثم "حفظ". */
public class PermissionsPanel extends JPanel implements Refreshable {
    private static final int COL_MANAGER = 2, COL_ASSOCIATE = 3, COL_SECRETARY = 4;
    private final PermissionService service = new PermissionService();
    private final Permission[] perms = Permission.values();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"القسم", "الصلاحية", "المدير", "المحامي", "السكرتير"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = UI.table(model);

    /**
     * ينشئ كائن PermissionsPanel.
     */
    public PermissionsPanel() {
        super(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        table.setRowSorter(null);
        table.setRowHeight(42);
        for (int c = COL_MANAGER; c <= COL_SECRETARY; c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(new CheckCell());
            table.getColumnModel().getColumn(c).setMaxWidth(110);
            table.getColumnModel().getColumn(c).setMinWidth(90);
        }
        table.getColumnModel().getColumn(0).setMinWidth(110);
        table.getColumnModel().getColumn(0).setMaxWidth(150);
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint()), c = table.columnAtPoint(e.getPoint());
                if (r >= 0 && (c == COL_ASSOCIATE || c == COL_SECRETARY))
                    model.setValueAt(!((Boolean) model.getValueAt(r, c)), r, c);
            }
        });

        JButton save = new JButton("حفظ الصلاحيات");
        save.putClientProperty("style", "primary");
        save.addActionListener(e -> save());
        JButton reset = new JButton("استعادة الافتراضي");
        reset.addActionListener(e -> reset());
        JLabel note = new JLabel("<html><body dir='rtl'>المدير يملك كل الصلاحيات دائماً. تُطبَّق التغييرات على المحامي والسكرتير عند <b>دخولهم التالي</b>.</body></html>");
        note.setFont(Theme.SMALL);
        note.setForeground(Theme.MUTED);
        Card bar = new Card(new BorderLayout(14, 0), 10);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        btns.setOpaque(false);
        btns.add(save);
        btns.add(reset);
        bar.add(btns, BorderLayout.LINE_START);
        bar.add(note, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UI.heading(new JLabel("التحكم بالصلاحيات"), new JLabel("حدّد ما يستطيع المحامي والسكرتير فعله في المنظومة")), BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);
        Card tableCard = new Card(new BorderLayout(), 0);
        tableCard.add(UI.scroll(table), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            service.reload();
            model.setRowCount(0);
            Set<Permission> a = Permissions.of(Role.ASSOCIATE), s = Permissions.of(Role.SECRETARY);
            String prev = "";
            for (Permission p : perms) {
                model.addRow(new Object[]{p.getGroup().equals(prev) ? "" : p.getGroup(), p.getLabel(), Boolean.TRUE, a.contains(p), s.contains(p)});
                prev = p.getGroup();
            }
        } catch (LfmsException e) { UI.error(this, e.getMessage()); }
    }

    private void save() {
        try {
            Set<Permission> a = EnumSet.noneOf(Permission.class), s = EnumSet.noneOf(Permission.class);
            for (int i = 0; i < perms.length; i++) {
                if ((Boolean) model.getValueAt(i, COL_ASSOCIATE)) a.add(perms[i]);
                if ((Boolean) model.getValueAt(i, COL_SECRETARY)) s.add(perms[i]);
            }
            service.save(Role.ASSOCIATE, a);
            service.save(Role.SECRETARY, s);
            UI.success(this, "تم حفظ الصلاحيات. ستُطبَّق عند دخول المحامي والسكرتير في المرة القادمة.");
        } catch (LfmsException e) { UI.error(this, e.getMessage()); }
    }

    private void reset() {
        if (!UI.confirm(this, "هل تريد إعادة صلاحيات المحامي والسكرتير إلى القيم الافتراضية؟")) return;
        try {
            service.resetToDefaults(Role.ASSOCIATE);
            service.resetToDefaults(Role.SECRETARY);
            refresh();
        } catch (LfmsException e) { UI.error(this, e.getMessage()); }
    }

    /** خلية مربع اختيار مرسومة بالكود (عمود المدير معطّل دائماً) */
    private static class CheckCell extends JComponent implements TableCellRenderer {
        private boolean on, enabledCol;
        private Color rowBg = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            on = Boolean.TRUE.equals(v);
            enabledCol = c != COL_MANAGER;
            rowBg = r % 2 == 0 ? Color.WHITE : Theme.ZEBRA;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.g2(g);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int s = 22, x = (getWidth() - s) / 2, y = (getHeight() - s) / 2;
            if (on) {
                g2.setColor(enabledCol ? Theme.PRIMARY : new Color(0x94A3B8));
                g2.fillRoundRect(x, y, s, s, 7, 7);
                Icons.paint("check", g2, x + 3, y + 3, s - 6, Color.WHITE);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x, y, s, s, 7, 7);
                g2.setColor(Theme.BORDER_DARK);
                g2.drawRoundRect(x, y, s - 1, s - 1, 7, 7);
            }
            g2.dispose();
        }
    }
}
