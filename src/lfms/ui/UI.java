package lfms.ui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** واجهة موحدة لأدوات الواجهة (رسائل، جداول، تواريخ). بقية الشاشات تتعامل معها فقط. */
public final class UI {
    private UI() { }

    public static final ComponentOrientation RTL = ComponentOrientation.RIGHT_TO_LEFT;
    public static final Color PRIMARY = Theme.PRIMARY;
    public static final Color BG = Theme.BG;

    /**
     * ينفّذ العملية: setup.
     */
    public static void setup() { Theme.install(); }

    // ---------- الرسائل ----------
    /**
     * ينفّذ العملية: info.
     *
     * @param p الكائن أو المعامل المطلوب
     * @param m المعامل
     */
    public static void info(Component p, String m)    { Dialogs.show(p, Dialogs.Kind.INFO, "معلومة", m, "موافق"); }
    /**
     * ينفّذ العملية: success.
     *
     * @param p الكائن أو المعامل المطلوب
     * @param m المعامل
     */
    public static void success(Component p, String m) { Dialogs.show(p, Dialogs.Kind.SUCCESS, "تمت العملية", m, "موافق"); }
    /**
     * ينفّذ العملية: error.
     *
     * @param p الكائن أو المعامل المطلوب
     * @param m المعامل
     */
    public static void error(Component p, String m)   { Dialogs.show(p, Dialogs.Kind.ERROR, "تنبيه", m, "موافق"); }
    /**
     * ينفّذ العملية: confirm.
     *
     * @param p الكائن أو المعامل المطلوب
     * @param m المعامل
     * @return نتيجة العملية
     */
    public static boolean confirm(Component p, String m) { return Dialogs.show(p, Dialogs.Kind.QUESTION, "تأكيد", m, "نعم", "إلغاء") == 0; }

    // ---------- الجداول ----------
    /**
     * ينفّذ العملية: model.
     *
     * @param cols أسماء الأعمدة
     * @return نتيجة العملية
     */
    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /**
     * ينفّذ العملية: table.
     *
     * @param m المعامل
     * @return نتيجة العملية
     */
    public static JTable table(DefaultTableModel m) { return Tables.create(m); }

    /**
     * ينفّذ العملية: scroll.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    /**
     * ينفّذ العملية: area.
     *
     * @param a المعامل الأول
     * @return نتيجة العملية
     */
    public static JScrollPane area(JTextArea a) {
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(a);
        sp.setBorder(new RoundedBorder(10, 2, 2));
        sp.setPreferredSize(new Dimension(300, 84));
        return sp;
    }

    // ---------- التواريخ والمبالغ ----------
    private static void styleSpinner(JSpinner s) {
        s.setBorder(new RoundedBorder(10, 2, 4));
        for (Component c : s.getComponents())      // تسطيح أسهم الزيادة والنقصان
            if (c instanceof AbstractButton) { AbstractButton b = (AbstractButton) c; b.setBorder(BorderFactory.createEmptyBorder()); b.setBackground(Color.WHITE); b.setContentAreaFilled(true); }
        if (s.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
            tf.setBorder(new EmptyBorder(4, 8, 4, 8));
            tf.setBackground(Color.WHITE);
        }
    }

    /**
     * ينفّذ العملية: date time spinner.
     *
     * @param v القيمة
     * @return نتيجة العملية
     */
    public static JSpinner dateTimeSpinner(LocalDateTime v) {
        JSpinner s = new JSpinner(new SpinnerDateModel(toDate(v == null ? LocalDateTime.now().plusDays(1).withMinute(0) : v), null, null, Calendar.MINUTE));
        s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd HH:mm"));
        styleSpinner(s);
        return s;
    }

    /**
     * ينفّذ العملية: date spinner.
     *
     * @param v القيمة
     * @return نتيجة العملية
     */
    public static JSpinner dateSpinner(LocalDate v) {
        JSpinner s = new JSpinner(new SpinnerDateModel(toDate((v == null ? LocalDate.now() : v).atStartOfDay()), null, null, Calendar.DAY_OF_MONTH));
        s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd"));
        styleSpinner(s);
        return s;
    }

    /**
     * يعيد date time.
     *
     * @param s الكائن المطلوب
     * @return قيمة date time
     */
    public static LocalDateTime getDateTime(JSpinner s) { return LocalDateTime.ofInstant(((Date) s.getValue()).toInstant(), ZoneId.systemDefault()); }
    /**
     * يعيد date.
     *
     * @param s الكائن المطلوب
     * @return قيمة date
     */
    public static LocalDate getDate(JSpinner s) { return getDateTime(s).toLocalDate(); }
    private static Date toDate(LocalDateTime t) { return Date.from(t.atZone(ZoneId.systemDefault()).toInstant()); }

    /**
     * تحويل نص إلى مبلغ. الفارغ = صفر، والخطأ = null
     *
     * @param s الكائن المطلوب
     * @return نتيجة العملية
     */
    public static BigDecimal parseMoney(String s) {
        try {
            String t = s == null ? "" : s.trim().replace(',', '.');
            return t.isEmpty() ? BigDecimal.ZERO : new BigDecimal(t);
        } catch (NumberFormatException e) { return null; }
    }

    /**
     * ينفّذ العملية: window.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public static Window window(Component c) {
        return c == null ? null : (c instanceof Window ? (Window) c : SwingUtilities.getWindowAncestor(c));
    }

    /**
     * ينفّذ العملية: nz.
     *
     * @param s الكائن المطلوب
     * @return نتيجة العملية
     */
    public static String nz(String s) { return s == null ? "" : s; }

    /**
     * عنوان صفحة: عنوان كبير + وصف رمادي
     *
     * @param title العنوان
     * @param subtitle قيمة subtitle
     * @return نتيجة العملية
     */
    public static JPanel heading(JLabel title, JLabel subtitle) {
        title.setFont(Theme.H1);
        title.setForeground(Theme.NAVY);
        subtitle.setFont(Theme.FONT);
        subtitle.setForeground(Theme.MUTED);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(title);
        p.add(subtitle);
        return p;
    }
}
