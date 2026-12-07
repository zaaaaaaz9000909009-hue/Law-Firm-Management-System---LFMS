package lfms.ui;

import java.awt.Component;
import javax.swing.JTextField;
import lfms.exception.LfmsException;
import lfms.exception.ValidationException;
import lfms.service.AuthService;
import lfms.util.PasswordPolicy;

/**
 * إعداد أول تشغيل: عندما لا يوجد أي مستخدم في القاعدة يطلب البرنامج من صاحب المكتب إنشاء حساب المدير
 * بكلمة مرور يختارها بنفسه. لا توجد حسابات أو كلمات مرور افتراضية في المنظومة.
 */
public final class FirstRunDialog {
    private FirstRunDialog() { }

    /**
     * يعرض نافذة إنشاء المدير الأول ويكررها حتى ينجح الإنشاء أو يلغي المستخدم.
     *
     * @param parent النافذة الأم
     * @return true إن أُنشئ الحساب، false إن ألغى المستخدم
     */
    public static boolean show(Component parent) {
        AuthService auth = new AuthService();
        while (true) {
            FormDialog d = new FormDialog(parent, "إعداد أول تشغيل: إنشاء حساب المدير");
            JTextField username = new JTextField();
            JTextField fullName = new JTextField();
            PasswordInput pass = new PasswordInput();
            PasswordInput again = new PasswordInput();
            d.addRow("اسم المستخدم * (إنجليزي، 3 أحرف فأكثر)", username);
            d.addRow("الاسم الكامل *", fullName);
            d.addRow("كلمة المرور * (8 أحرف على الأقل، فيها حرف ورقم)", pass);
            d.addRow("تأكيد كلمة المرور *", again);
            d.setValidator(() -> {
                if (username.getText().trim().isEmpty() || fullName.getText().trim().isEmpty()) return "اسم المستخدم والاسم الكامل مطلوبان";
                String pw = new String(pass.getPassword());
                try { PasswordPolicy.check(pw, username.getText().trim()); }
                catch (ValidationException e) { return e.getMessage(); }
                return pw.equals(new String(again.getPassword())) ? null : "تأكيد كلمة المرور غير مطابق";
            });
            if (!d.open()) return false;
            try {
                auth.createFirstAdmin(username.getText().trim(), fullName.getText().trim(), new String(pass.getPassword()));
                UI.info(parent, "تم إنشاء حساب المدير. سجّل الدخول الآن بالبيانات التي اخترتها.");
                return true;
            } catch (LfmsException e) {
                UI.error(parent, e.getMessage());
            }
        }
    }
}
