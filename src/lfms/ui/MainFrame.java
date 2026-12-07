package lfms.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import lfms.model.Role;
import lfms.model.User;
import lfms.service.AuthService;
import lfms.util.AppSession;

/** النافذة الرئيسية: شريط جانبي + منطقة المحتوى. عناصر القائمة تظهر حسب دور المستخدم (موظف أو موكل). */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JComponent> pages = new HashMap<>();
    private final List<Sidebar.Item> items = new ArrayList<>();
    private final Sidebar sidebar;

    /**
     * ينشئ كائن MainFrame.
     */
    public MainFrame() {
        super("منظومة إدارة مكتب المحاماة - LFMS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(Icons.image("scale", 64, Theme.NAVY_DARK, Theme.GOLD));
        setSize(1340, 760);
        setMinimumSize(new Dimension(1240, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        User u = AppSession.getUser();
        Role r = u.getRole();
        setTitle("منظومة إدارة مكتب المحاماة - " + u.getFullName() + " (" + u.getUsername() + ")");

        page("dashboard", "الرئيسية", "dashboard", new DashboardPanel());
        page("clients", "الموكلون", "clients", new ClientsPanel());
        page("cases", "القضايا", "cases", new CasesPanel());
        page("sessions", "الجلسات", "sessions", new SessionsPanel());
        page("documents", "المستندات", "documents", new DocumentsPanel());
        if (r.canViewFinance()) page("billing", "الفواتير والدفعات", "billing", new BillingPanel());
        if (r.canViewReports()) page("reports", "التقارير", "reports", new ReportsPanel());
        if (r.canManageUsers()) page("users", "المستخدمون", "users", new UsersPanel());
        if (r.canManagePermissions()) page("permissions", "الصلاحيات", "key", new PermissionsPanel());
        if (r.canBackup()) page("backup", "النسخ الاحتياطي", "backup", new BackupPanel());

        sidebar = new Sidebar(u, items, this::show, this::logout);
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.LINE_START);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        root.applyComponentOrientation(UI.RTL);
        sidebar.select("dashboard");
        show("dashboard");
    }

    private void page(String key, String label, String icon, JComponent comp) {
        items.add(new Sidebar.Item(key, label, icon));
        pages.put(key, comp);
        content.add(comp, key);
    }

    private void show(String key) {
        cards.show(content, key);
        JComponent c = pages.get(key);
        if (c instanceof Refreshable) ((Refreshable) c).refresh();
    }

    private void logout() {
        new AuthService().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
