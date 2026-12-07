package lfms.ui;

import java.awt.*;
import java.security.SecureRandom;
import javax.swing.*;
import lfms.exception.LfmsException;
import lfms.model.User;
import lfms.service.AuthService;
import lfms.util.AppConfig;

/** نافذة تسجيل الدخول + توثيق ثنائي اختياري (رمز تحقق). */
public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService();
    private final LoginPanel panel;

    /**
     * ينشئ كائن LoginFrame.
     */
    public LoginFrame() {
        super("منظومة إدارة مكتب المحاماة - تسجيل الدخول");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(Icons.image("scale", 64, Theme.NAVY_DARK, Theme.GOLD));
        panel = new LoginPanel(this::doLogin);
        setContentPane(panel);
        setSize(960, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        panel.applyComponentOrientation(UI.RTL);
        getRootPane().setDefaultButton(panel.login);
        panel.reloadUsers();
    }

    /** يُستدعى من Main عند فشل الاتصال الأول */
    public void openConnectionSettings() {
        panel.openSettings();
    }

    /**
     * أول تشغيل على قاعدة فارغة: يطلب إنشاء حساب المدير (لا توجد حسابات افتراضية)، ثم يحدّث قائمة الأسماء.
     * إن ألغى المستخدم الإعداد يُغلَق البرنامج لأنه لا يمكن الدخول بلا حساب.
     */
    public void ensureSetup() {
        try {
            if (auth.needsSetup()) {
                if (!FirstRunDialog.show(this)) System.exit(0);
                panel.reloadUsers();
            }
        } catch (LfmsException ignored) {
            // القاعدة غير متاحة الآن: يُعاد الفحص بعد ضبط الاتصال
        }
    }

    private void doLogin(String u, String p) {
        if (u.isEmpty() || p.isEmpty()) { UI.error(this, "أدخل اسم المستخدم وكلمة المرور"); return; }
        try {
            User user = auth.login(u, p);
            if (AppConfig.MFA_ENABLED && !verifyCode()) { auth.logout(); return; }
            AppConfig.rememberUser(user.getUsername());
            dispose();
            new MainFrame().setVisible(true);
        } catch (LfmsException ex) { UI.error(this, ex.getMessage()); }
    }

    /** التوثيق متعدد العوامل (محاكاة): يُولّد رمزاً من 6 أرقام ويُطلب إدخاله. */
    private boolean verifyCode() {
        String code = String.format("%06d", new SecureRandom().nextInt(1000000));
        FormDialog d = new FormDialog(this, "التحقق بخطوتين");
        JTextField in = new JTextField();
        JLabel c = new JLabel(code);
        c.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 22));
        c.setForeground(Theme.PRIMARY);
        d.addRow("رمز التحقق (محاكاة إرسال SMS)", c);
        d.addRow("أدخل الرمز", in);
        d.setValidator(() -> code.equals(in.getText().trim()) ? null : "رمز التحقق غير صحيح");
        return d.open();
    }
}
