package lfms.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * نافذة نموذج حديثة: عنوان + حقول في عمودين (العنوان فوق كل حقل) + أزرار حفظ/إلغاء.
 * تُستخدم في كل شاشات الإدخال لتقليل تكرار الكود.
 */
public class FormDialog {
    public interface Validator { String validate(); }

    private final Component parent;
    private final String title;
    private final List<Object[]> rows = new ArrayList<>();
    private Validator validator;
    private boolean ok = false;
    private JDialog dlg;

    /**
     * ينشئ كائن FormDialog.
     *
     * @param parent النافذة أو المكوّن الأب
     * @param title العنوان
     */
    public FormDialog(Component parent, String title) { this.parent = parent; this.title = title; }

    /**
     * يضبط validator.
     *
     * @param v القيمة
     */
    public void setValidator(Validator v) { this.validator = v; }

    /**
     * يضيف row.
     *
     * @param label النص الظاهر
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public JComponent addRow(String label, JComponent c) {
        rows.add(new Object[]{label, c});
        return c;
    }

    /** بناء محتوى النموذج (منفصل ليسهل اختباره) */
    JPanel buildContent(Runnable onSave, Runnable onCancel) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JLabel t = new JLabel(title);
        t.setFont(Theme.H2);
        t.setForeground(Theme.NAVY);
        JPanel bar = new JPanel();
        bar.setBackground(Theme.GOLD);
        bar.setPreferredSize(new Dimension(40, 4));
        JPanel barWrap = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        barWrap.setOpaque(false);
        barWrap.add(bar);
        JPanel head = new JPanel(new BorderLayout(0, 8));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(20, 24, 6, 24));
        head.add(t, BorderLayout.CENTER);
        head.add(barWrap, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(8, 18, 4, 18));
        int col = 0, gy = 0;
        for (Object[] r : rows) {
            String label = (String) r[0];
            JComponent c = (JComponent) r[1];
            boolean wide = c instanceof JScrollPane || c instanceof JPanel;
            if (c instanceof JTextField || c instanceof JComboBox || c instanceof JSpinner) c.setPreferredSize(new Dimension(270, 38));
            JPanel cell = new JPanel(new BorderLayout(0, 5));
            cell.setOpaque(false);
            JLabel l = new JLabel(label.isEmpty() ? " " : label);
            l.setFont(Theme.SMALL_BOLD);
            l.setForeground(Theme.LABEL);
            cell.add(l, BorderLayout.NORTH);
            cell.add(c, BorderLayout.CENTER);
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(5, 6, 5, 6);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            if (wide) {
                if (col == 1) { gy++; col = 0; }
                g.gridx = 0; g.gridy = gy; g.gridwidth = 2;
                gy++;
            } else {
                g.gridx = col; g.gridy = gy;
                if (col == 1) { gy++; col = 0; } else col = 1;
            }
            form.add(cell, g);
        }

        JButton save = new JButton("حفظ");
        save.putClientProperty("style", "primary");
        save.addActionListener(e -> onSave.run());
        JButton cancel = new JButton("إلغاء");
        cancel.addActionListener(e -> onCancel.run());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        foot.setBackground(new Color(0xF8FAFC));
        foot.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));
        foot.add(save);
        foot.add(cancel);

        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(foot, BorderLayout.SOUTH);
        root.putClientProperty("saveButton", save);
        return root;
    }

    /**
     * يعرض النافذة ويرجع true إذا ضغط المستخدم "حفظ" واجتازت البيانات التحقق
     *
     * @return نتيجة العملية
     */
    public boolean open() {
        dlg = new JDialog(UI.window(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = buildContent(() -> {
            String err = validator == null ? null : validator.validate();
            if (err != null) { UI.error(dlg, err); return; }
            ok = true;
            dlg.dispose();
        }, () -> dlg.dispose());
        dlg.setContentPane(content);
        dlg.getRootPane().setDefaultButton((JButton) content.getClientProperty("saveButton"));
        dlg.getRootPane().registerKeyboardAction(e -> dlg.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.pack();
        dlg.setLocationRelativeTo(UI.window(parent));
        dlg.applyComponentOrientation(UI.RTL);
        dlg.setVisible(true);
        return ok;
    }
}
