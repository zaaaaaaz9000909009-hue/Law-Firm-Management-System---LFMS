package lfms.ui;

import java.awt.*;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.swing.*;
import lfms.util.AppConfig;
import lfms.util.DB;

/** إعدادات الاتصال بقاعدة البيانات: جهاز واحد (SQLite) أو شبكة محلية (MySQL على الجهاز الرئيسي عبر IP). */
final class ConnectionSettingsDialog {
    private static final String[] KEYS = {"db.mode", "mysql.host", "mysql.port", "mysql.database", "mysql.user", "mysql.password"};

    private ConnectionSettingsDialog() { }

    /** يرجع true إذا حُفظت الإعدادات */
    static boolean show(Component parent) {
        String[] snapshot = new String[KEYS.length];
        for (int i = 0; i < KEYS.length; i++) snapshot[i] = AppConfig.get(KEYS[i]);

        FormDialog d = new FormDialog(parent, "إعدادات الاتصال بقاعدة البيانات");
        JComboBox<String> mode = new JComboBox<>(new String[]{"جهاز واحد - SQLite (بدون خادم)", "شبكة محلية - MySQL (جهاز رئيسي + أجهزة أخرى)"});
        mode.setSelectedIndex(AppConfig.isMySql() ? 1 : 0);
        JTextField host = new JTextField(AppConfig.host());
        JTextField port = new JTextField(AppConfig.port());
        JTextField db = new JTextField(AppConfig.dbName());
        JTextField user = new JTextField(AppConfig.dbUser());
        PasswordInput pass = new PasswordInput();
        pass.setText(AppConfig.dbPass());

        JLabel ips = new JLabel("<html><body dir='rtl'>عنوان IP لهذا الجهاز: <b>" + localIps() + "</b></body></html>");
        ips.setFont(Theme.SMALL);
        ips.setForeground(Theme.MUTED);
        JLabel result = new JLabel(" ");
        result.setFont(Theme.SMALL_BOLD);
        JButton test = new JButton("اختبار الاتصال");
        JPanel testRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 0));
        testRow.setOpaque(false);
        testRow.add(test);
        testRow.add(result);

        Runnable enable = () -> {
            boolean my = mode.getSelectedIndex() == 1;
            for (JComponent c : new JComponent[]{host, port, db, user, pass}) c.setEnabled(my);
            pass.getField().setEnabled(my);
        };
        mode.addActionListener(e -> enable.run());
        enable.run();

        Runnable apply = () -> {
            AppConfig.set("db.mode", mode.getSelectedIndex() == 1 ? "mysql" : "sqlite");
            AppConfig.set("mysql.host", host.getText());
            AppConfig.set("mysql.port", port.getText());
            AppConfig.set("mysql.database", db.getText());
            AppConfig.set("mysql.user", user.getText());
            AppConfig.set("mysql.password", new String(pass.getPassword()));
            DB.reset();
        };
        test.addActionListener(e -> {
            apply.run();
            result.setText("جارٍ الاتصال ...");
            result.paintImmediately(result.getVisibleRect());
            String err = DB.testConnection();
            if (err == null) { result.setForeground(Theme.SUCCESS); result.setText("نجح الاتصال"); }
            else { result.setForeground(Theme.DANGER); result.setText("فشل الاتصال"); UI.error(parent, "تعذر الاتصال:\n" + err); }
        });

        d.addRow("نوع الاتصال", mode);
        d.addRow("عنوان IP للجهاز الرئيسي (الخادم)", host);
        d.addRow("المنفذ (Port)", port);
        d.addRow("اسم القاعدة", db);
        d.addRow("مستخدم القاعدة", user);
        d.addRow("كلمة مرور القاعدة", pass);
        d.addRow("", ips);
        d.addRow("", testRow);
        d.setValidator(() -> (mode.getSelectedIndex() == 1 && (host.getText().trim().isEmpty() || user.getText().trim().isEmpty()))
                ? "اكتب عنوان IP الجهاز الرئيسي واسم المستخدم" : null);

        if (!d.open()) {
            for (int i = 0; i < KEYS.length; i++) AppConfig.set(KEYS[i], snapshot[i]);
            DB.reset();
            return false;
        }
        apply.run();
        try {
            AppConfig.save();
        } catch (IOException e) {
            UI.error(parent, "تعذر حفظ ملف الإعدادات: " + e.getMessage());
            return false;
        }
        return true;
    }

    /** عناوين IPv4 المحلية لهذا الجهاز (ليعرف المستخدم ماذا يكتب في الأجهزة الأخرى) */
    static String localIps() {
        List<String> out = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            while (ifs != null && ifs.hasMoreElements()) {
                NetworkInterface n = ifs.nextElement();
                if (!n.isUp() || n.isLoopback()) continue;
                Enumeration<InetAddress> as = n.getInetAddresses();
                while (as.hasMoreElements()) {
                    InetAddress a = as.nextElement();
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) out.add(a.getHostAddress());
                }
            }
        } catch (Exception ignored) { }
        return out.isEmpty() ? "غير معروف" : String.join("  ،  ", out);
    }
}
