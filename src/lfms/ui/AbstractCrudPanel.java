package lfms.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lfms.exception.LfmsException;
import lfms.model.User;
import lfms.util.AppSession;

/**
 * لوحة عامة مجردة (Abstract) لكل صفحات القوائم: عنوان + شريط أدوات (بحث وأزرار) + جدول داخل بطاقة.
 * نمط Template Method: الهيكل ثابت هنا، وكل صفحة تنفذ reload() لتعبئة جدولها.
 */
public abstract class AbstractCrudPanel extends JPanel implements Refreshable {
    protected final User user = AppSession.getUser();
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JTextField searchField = new HintField("ابحث هنا ...", 20);
    protected final JPanel north = flow();
    protected final JPanel south = flow();
    private final JLabel title = new JLabel(" ");
    private final JLabel subtitle = new JLabel(" ");
    private final JLabel count = new JLabel(" ");
    private int buttons = 0;

    private static JPanel flow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        p.setOpaque(false);
        return p;
    }

    /**
     * ينشئ كائن AbstractCrudPanel.
     *
     * @param searchable قيمة searchable
     * @param columns أسماء الأعمدة
     */
    protected AbstractCrudPanel(boolean searchable, String... columns) {
        super(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        model = UI.model(columns);
        table = UI.table(model);

        if (searchable) {
            JButton b = new JButton("بحث");
            b.putClientProperty("style", "secondary");
            b.addActionListener(e -> refresh());
            searchField.addActionListener(e -> refresh());
            north.add(searchField);
            north.add(b);
        }
        // صفّان متراصّان (البحث ثم الأزرار) حتى لا تتداخل العناصر في النوافذ الصغيرة
        Card toolbar = new Card(new BorderLayout(0, 8), 10);
        toolbar.add(north, BorderLayout.NORTH);
        toolbar.add(south, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UI.heading(title, subtitle), BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        count.setFont(Theme.SMALL);
        count.setForeground(Theme.MUTED);
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEADING, 14, 8));
        foot.setBackground(new Color(0xF8FAFC));
        foot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        foot.add(count);
        Card tableCard = new Card(new BorderLayout(), 0);
        tableCard.add(UI.scroll(table), BorderLayout.CENTER);
        tableCard.add(foot, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    /**
     * عنوان الصفحة والوصف تحته
     *
     * @param t النص أو النوع
     * @param sub قيمة sub
     */
    protected void setHeading(String t, String sub) { title.setText(t); subtitle.setText(sub); }

    /**
     * تعبئة الجدول (كل صفحة تنفذها بطريقتها)
     *
     * @param query نص البحث
     */
    protected abstract void reload(String query);

    @Override
    public final void refresh() {
        try {
            reload(searchField.getText().trim());
            count.setText("عدد السجلات: " + model.getRowCount());
        } catch (LfmsException ex) { UI.error(this, ex.getMessage()); }
    }

    /**
     * إضافة زر في شريط الأدوات: الأول أساسي، "حذف" أحمر، والبقية ثانوية
     *
     * @param text النص
     * @param action الإجراء المطلوب تنفيذه
     * @return نتيجة العملية
     */
    protected JButton addAction(String text, Runnable action) {
        JButton b = new JButton(text);
        String style = text.contains("حذف") ? "danger" : (buttons == 0 ? "primary" : "secondary");
        b.putClientProperty("style", style);
        buttons++;
        b.addActionListener(e -> {
            try { action.run(); }
            catch (lfms.exception.StaleDataException ex) { UI.error(this, ex.getMessage()); refresh(); }
            catch (LfmsException | IllegalArgumentException ex) { UI.error(this, ex.getMessage()); }
            catch (RuntimeException ex) { ex.printStackTrace(); UI.error(this, "حدث خطأ غير متوقع: " + ex); }
        });
        south.add(b);
        return b;
    }

    /**
     * رقم الصف المحدد في النموذج (-1 إذا لم يُحدد شيء)
     *
     * @return نتيجة العملية
     */
    protected int selected() {
        int r = table.getSelectedRow();
        if (r < 0) { UI.error(this, "الرجاء اختيار سجل من الجدول أولاً"); return -1; }
        return table.convertRowIndexToModel(r);
    }
}
