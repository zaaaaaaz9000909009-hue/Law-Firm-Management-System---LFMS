package lfms;

import java.util.Locale;
import javax.swing.SwingUtilities;
import lfms.service.BackupService;
import lfms.ui.LoginFrame;
import lfms.ui.UI;
import lfms.util.AppConfig;
import lfms.util.DB;

/** نقطة بداية البرنامج. */
public class Main {
    /**
     * ينفّذ العملية: main.
     *
     * @param args قيمة args
     */
    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH);   // أرقام لاتينية موحدة في التواريخ والمبالغ
        SwingUtilities.invokeLater(() -> {
            UI.setup();
            LoginFrame login = new LoginFrame();
            String err = DB.testConnection();
            if (err != null) {
                // لا نغلق البرنامج: نسمح بتعديل إعدادات الاتصال ثم نتابع
                String hint = AppConfig.isMySql()
                        ? "تأكد أن الجهاز الرئيسي يعمل وأن MySQL شغّال، وأن عنوان IP والمنفذ وبيانات المستخدم صحيحة، وأن جدار الحماية يسمح بالمنفذ " + AppConfig.port() + "."
                        : "تأكد من وجود مكتبة sqlite-jdbc في مجلد lib وإضافتها من Properties > Libraries، وأن مجلد المشروع قابل للكتابة (ملف القاعدة: " + DB.filePath() + ").";
                UI.error(null, "تعذر الاتصال بقاعدة البيانات.\n" + hint + "\n\nالتفاصيل: " + err);
                if (UI.confirm(null, "هل تريد فتح إعدادات الاتصال الآن؟")) login.openConnectionSettings();
            } else {
                new Thread(BackupService::autoBackupIfDue).start();   // نسخة احتياطية يومية تلقائية
                login.ensureSetup();                                  // أول تشغيل: إنشاء حساب المدير
            }
            login.setVisible(true);
        });
    }
}
