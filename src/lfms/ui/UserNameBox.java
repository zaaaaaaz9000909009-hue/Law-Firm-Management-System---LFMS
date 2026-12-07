package lfms.ui;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * حقل اسم المستخدم: قائمة منسدلة قابلة للكتابة (ComboBox). تُعرض فيها أسماء المستخدمين لاختيار أحدها،
 * ويمكن كتابة الاسم يدوياً أيضاً. تحميل الأسماء لا يُطلق أحداثاً حتى لا ينتقل المؤشر أثناء الكتابة.
 */
public class UserNameBox extends JComboBox<String> {
    private boolean quiet = false;

    /**
     * ينشئ كائن UserNameBox.
     */
    public UserNameBox() {
        super();
        setEditable(true);
        setToolTipText("اختر اسم المستخدم من القائمة أو اكتبه");
    }

    /**
     * النص الحالي (المكتوب أو المختار)
     *
     * @return قيمة text
     */
    public String getText() {
        Object o = getEditor().getItem();
        return o == null ? "" : o.toString();
    }

    /**
     * يضبط text.
     *
     * @param t النص أو النوع
     */
    public void setText(String t) {
        quiet = true;
        try {
            setSelectedItem(t);
            getEditor().setItem(t);
        } finally { quiet = false; }
    }

    /**
     * يستبدل قائمة الأسماء ويحافظ على ما كتبه المستخدم؛ إن كان الحقل فارغاً يُملأ بـ preselect
     *
     * @param names قيمة names
     * @param preselect قيمة preselect
     */
    public void setNames(List<String> names, String preselect) {
        String typed = getText();
        quiet = true;
        try {
            DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
            for (String n : names) m.addElement(n);
            setModel(m);
        } finally { quiet = false; }
        setText(typed.isEmpty() && preselect != null ? preselect : typed);
    }

    @Override
    protected void fireActionEvent() { if (!quiet) super.fireActionEvent(); }
}
