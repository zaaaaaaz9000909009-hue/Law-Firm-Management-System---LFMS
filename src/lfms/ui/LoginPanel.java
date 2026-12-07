package lfms.ui;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import lfms.util.AppConfig;

/** محتوى شاشة الدخول: جهة العلامة التجارية (متدرجة) + جهة النموذج البيضاء. */
public class LoginPanel extends JPanel {
    public final UserNameBox user = new UserNameBox();
    public final PasswordInput pass = new PasswordInput();
    private final JLabel connLabel = new JLabel();
    public final JButton login = new JButton("تسجيل الدخول");

    /**
     * ينشئ كائن LoginPanel.
     *
     * @param onLogin ما يُنفَّذ عند الدخول
     */
    public LoginPanel(BiConsumer<String, String> onLogin) {
        super(new BorderLayout());
        add(brand(), BorderLayout.CENTER);
        add(form(onLogin), BorderLayout.LINE_START);
    }

    private JComponent brand() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.NAVY_DARK, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.alpha(Color.WHITE, 10));
                g2.fillOval(-120, getHeight() - 260, 380, 380);
                g2.fillOval(getWidth() - 200, -140, 360, 360);
                g2.setColor(Theme.alpha(Theme.GOLD, 40));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(getWidth() / 2 - 150, getHeight() / 2 - 230, 300, 300);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        JComponent logo = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(130, 130); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(Theme.GOLD);
                g2.fillRoundRect(0, 0, 130, 130, 40, 40);
                Icons.paint("scale", g2, 25, 25, 80, Theme.NAVY_DARK);
                g2.dispose();
            }
        };
        JLabel t = new JLabel("منظومة إدارة مكتب المحاماة", SwingConstants.CENTER);
        t.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 30));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Law Firm Management System", SwingConstants.CENTER);
        s.setFont(new Font(Theme.FONT_NAME, Font.PLAIN, 15));
        s.setForeground(Theme.GOLD);
        JPanel feats = new JPanel(new GridLayout(3, 1, 0, 8));
        feats.setOpaque(false);
        for (String f : new String[]{"إدارة القضايا والجلسات والتنبيهات", "أرشفة المستندات وتتبع الإصدارات", "الأتعاب والفواتير وبوابة الموكلين"}) {
            JLabel l = new JLabel("●  " + f, SwingConstants.CENTER);
            l.setFont(Theme.FONT);
            l.setForeground(new Color(0xC9D6EA));
            feats.add(l);
        }
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, 22, 0); p.add(logo, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 6, 0); p.add(t, g);
        g.gridy = 2; g.insets = new Insets(0, 0, 30, 0); p.add(s, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 0, 0); p.add(feats, g);
        return p;
    }

    private JComponent form(BiConsumer<String, String> onLogin) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setPreferredSize(new Dimension(430, 100));
        p.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 44));

        JLabel h = new JLabel("مرحباً بعودتك");
        h.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 26));
        h.setForeground(Theme.NAVY);
        JLabel sub = new JLabel("سجّل دخولك للوصول إلى لوحة التحكم");
        sub.setFont(Theme.FONT);
        sub.setForeground(Theme.MUTED);
        user.setPreferredSize(new Dimension(300, 44));
        pass.setPreferredSize(new Dimension(300, 44));   // مع أيقونة العين لإظهار/إخفاء كلمة المرور
        login.putClientProperty("style", "primary");
        login.setPreferredSize(new Dimension(300, 46));
        Runnable go = () -> onLogin.accept(user.getText().trim(), new String(pass.getPassword()));
        login.addActionListener(e -> go.run());
        pass.addActionListener(e -> go.run());
        user.addActionListener(e -> pass.requestFocusInWindow());

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        int y = 0;
        g.gridy = y++; g.insets = new Insets(0, 0, 4, 0); p.add(h, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 26, 0); p.add(sub, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 5, 0); p.add(label("اسم المستخدم"), g);
        g.gridy = y++; g.insets = new Insets(0, 0, 14, 0); p.add(user, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 5, 0); p.add(label("كلمة المرور"), g);
        g.gridy = y++; g.insets = new Insets(0, 0, 22, 0); p.add(pass, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 18, 0); p.add(login, g);

        connLabel.setFont(Theme.SMALL);
        connLabel.setForeground(Theme.MUTED);
        refreshConnectionLabel();
        JButton settings = new JButton("إعدادات الاتصال");
        settings.putClientProperty("style", "ghost");
        settings.addActionListener(e -> openSettings());
        JPanel connRow = new JPanel(new BorderLayout(8, 0));
        connRow.setOpaque(false);
        connRow.add(connLabel, BorderLayout.CENTER);
        connRow.add(settings, BorderLayout.LINE_END);
        g.gridy = y++; g.insets = new Insets(18, 0, 0, 0); p.add(connRow, g);
        JLabel foot = new JLabel("الأكاديمية الليبية - الجبل الأخضر  |  Advanced OOP 2026");
        foot.setFont(Theme.SMALL);
        foot.setForeground(new Color(0x94A3B8));
        g.gridy = y; g.insets = new Insets(18, 0, 0, 0); p.add(foot, g);
        return p;
    }

    /** فتح إعدادات الاتصال ثم تحديث السطر الذي يعرض الاتصال الحالي */
    void openSettings() {
        if (ConnectionSettingsDialog.show(this)) {
            refreshConnectionLabel();
            reloadUsers();
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof LoginFrame) ((LoginFrame) w).ensureSetup();   // قاعدة جديدة فارغة => إنشاء المدير الأول
        }
    }

    /**
     * يملأ قائمة أسماء المستخدمين: فوراً من آخر من دخلوا من هذا الجهاز، ثم (في خيط منفصل حتى لا تتجمد الشاشة
     * إن كان الخادم بعيداً) من الحسابات النشطة في القاعدة.
     */
    void reloadUsers() {
        final java.util.List<String> recent = lfms.util.AppConfig.recentUsers();
        final String first = recent.isEmpty() ? null : recent.get(0);
        user.setNames(recent, first);
        if (!lfms.util.AppConfig.listUsers()) return;
        Thread t = new Thread(() -> {
            try {
                java.util.List<String> all = new java.util.ArrayList<>(recent);
                for (String n : new lfms.dao.UserDao().activeUsernames()) if (!all.contains(n)) all.add(n);
                SwingUtilities.invokeLater(() -> user.setNames(all, first));
            } catch (RuntimeException ignored) { /* القاعدة غير متاحة الآن: تبقى الأسماء المتذكَّرة فقط */ }
        }, "load-usernames");
        t.setDaemon(true);
        t.start();
    }

    void refreshConnectionLabel() { connLabel.setText("الاتصال: " + lfms.util.AppConfig.connectionLabel()); }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.SMALL_BOLD);
        l.setForeground(Theme.LABEL);
        return l;
    }
}
