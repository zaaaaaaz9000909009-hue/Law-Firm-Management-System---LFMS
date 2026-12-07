package lfms.ui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import lfms.exception.LfmsException;
import lfms.dao.*;
import lfms.model.*;
import lfms.model.Enums.*;
import lfms.service.AlertService;
import lfms.util.AppSession;
import lfms.util.Fmt;

/** لوحة المعلومات: بطاقات إحصائية + رسوم بيانية + الجلسات القادمة + التنبيهات. تتكيف مع دور المستخدم. */
public class DashboardPanel extends JPanel implements Refreshable {
    private final User user = AppSession.getUser();
    private final CaseDao caseDao = new CaseDao();
    private final SessionDao sessionDao = new SessionDao();
    private final ClientDao clientDao = new ClientDao();
    private final BillingDao billingDao = new BillingDao();

    private final StatCard c1 = new StatCard("القضايا الجارية", "cases", Theme.INFO, Theme.INFO_BG);
    private final StatCard c2 = new StatCard("جلسات خلال 14 يوماً", "sessions", Theme.WARNING, Theme.WARNING_BG);
    private StatCard c3, c4;
    private final BarChart bar = new BarChart();
    private final DonutChart donut = new DonutChart();
    private final ListCard sessionsCard = new ListCard("الجلسات القادمة");
    private final ListCard alertsCard = new ListCard("التنبيهات والمواعيد الحرجة");

    /**
     * ينشئ كائن DashboardPanel.
     */
    public DashboardPanel() {
        super(new BorderLayout());
        setBackground(Theme.BG);
        boolean finance = user.getRole().canViewFinance();
        c3 = user.getRole().canViewClients() && user.getRole().canViewAllCases()
                ? new StatCard("عدد الموكلين", "clients", Theme.SUCCESS, Theme.SUCCESS_BG)
                : new StatCard("قضايا مكسوبة", "check", Theme.SUCCESS, Theme.SUCCESS_BG);
        c4 = finance ? new StatCard("المتبقي من الأتعاب (د.ل)", "billing", Theme.DANGER, Theme.DANGER_BG)
                : new StatCard("إجمالي قضاياي", "dashboard", Theme.PURPLE, Theme.PURPLE_BG);

        JLabel hello = new JLabel("مرحباً بك، " + user.getFullName());
        JLabel sub = new JLabel(user.getRole() + "   |   اسم المستخدم: " + user.getUsername() + "   |   " + Fmt.d(LocalDate.now()));
        JPanel head = UI.heading(hello, sub);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(c1); stats.add(c2); stats.add(c3); stats.add(c4);

        Card barCard = chartCard("القضايا حسب النوع", bar);
        Card donutCard = chartCard("حالة القضايا", donut);
        JPanel charts = new JPanel(new GridBagLayout());
        charts.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.weighty = 1; g.gridy = 0;
        g.gridx = 0; g.weightx = 0.58; g.insets = new Insets(0, 0, 0, 7); charts.add(barCard, g);
        g.gridx = 1; g.weightx = 0.42; g.insets = new Insets(0, 7, 0, 0); charts.add(donutCard, g);

        JPanel lists = new JPanel(new GridLayout(1, 2, 14, 0));
        lists.setOpaque(false);
        lists.add(sessionsCard);
        lists.add(alertsCard);

        JPanel col = new TrackingPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(col, head, 56);
        col.add(Box.createVerticalStrut(12));
        add(col, stats, 100);
        col.add(Box.createVerticalStrut(8));
        add(col, charts, 290);
        col.add(Box.createVerticalStrut(8));
        add(col, lists, 290);

        JScrollPane sp = new JScrollPane(col);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        super.add(sp, BorderLayout.CENTER);
    }

    private static void add(JPanel col, JComponent c, int h) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.setPreferredSize(new Dimension(100, h));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        col.add(c);
    }

    private Card chartCard(String title, JComponent chart) {
        Card c = new Card(new BorderLayout(0, 6), 14);
        JLabel t = new JLabel(title);
        t.setFont(Theme.H2);
        t.setForeground(Theme.NAVY);
        c.add(t, BorderLayout.NORTH);
        c.add(chart, BorderLayout.CENTER);
        return c;
    }

    @Override
    public void refresh() {
        try {
            List<LegalCase> cases = caseDao.search("", user);
            int open = 0, won = 0;
            Map<CaseType, Integer> byType = new EnumMap<>(CaseType.class);
            Map<CaseStatus, Integer> byStatus = new EnumMap<>(CaseStatus.class);
            for (LegalCase c : cases) {
                if (c.getStatus() == CaseStatus.OPEN) open++;
                if (c.getStatus() == CaseStatus.WON) won++;
                byType.merge(c.getCaseType(), 1, Integer::sum);
                byStatus.merge(c.getStatus(), 1, Integer::sum);
            }
            List<CourtSession> upcoming = sessionDao.upcoming(user, 14);
            c1.setValue(String.valueOf(open));
            c2.setValue(String.valueOf(upcoming.size()));
            if (!(user.getRole().canViewClients() && user.getRole().canViewAllCases())) c3.setValue(String.valueOf(won));
            else c3.setValue(String.valueOf(clientDao.search("").size()));
            if (user.getRole().canViewFinance()) {
                BigDecimal rest = BigDecimal.ZERO;
                for (Invoice i : billingDao.search("", user)) rest = rest.add(i.getBalance());
                c4.setValue(Fmt.money(rest));
            } else c4.setValue(String.valueOf(cases.size()));

            Color[] palette = {Theme.PRIMARY, Theme.GOLD, Theme.SUCCESS, Theme.PURPLE, Theme.DANGER};
            String[] tl = new String[byType.size()]; double[] tv = new double[byType.size()]; int i = 0;
            for (Map.Entry<CaseType, Integer> e : byType.entrySet()) { tl[i] = e.getKey().toString(); tv[i++] = e.getValue(); }
            bar.setData(tl, tv, palette);
            Color[] sc = {Theme.INFO, Theme.SUCCESS, Theme.DANGER, Theme.WARNING, Theme.GRAY};
            String[] sl = new String[byStatus.size()]; double[] sv = new double[byStatus.size()]; Color[] scol = new Color[byStatus.size()]; i = 0;
            for (Map.Entry<CaseStatus, Integer> e : byStatus.entrySet()) { sl[i] = e.getKey().toString(); sv[i] = e.getValue(); scol[i] = sc[e.getKey().ordinal() % sc.length]; i++; }
            donut.setData(sl, sv, scol, "قضية");

            List<String[]> sr = new ArrayList<>();
            for (CourtSession s : upcoming) sr.add(new String[]{"قضية " + s.getCaseNumber() + " - " + UI.nz(s.getCourtName()), Fmt.dt(s.getSessionDate()) + "  |  قاعة " + UI.nz(s.getHall())});
            sessionsCard.setRows(sr, Theme.PRIMARY, "لا توجد جلسات قادمة");
            List<String[]> ar = new ArrayList<>();
            for (String a : new AlertService().alerts(user)) ar.add(new String[]{a, " "});
            alertsCard.setRows(ar, Theme.WARNING, "لا توجد تنبيهات حالياً");
        } catch (LfmsException e) { UI.error(this, e.getMessage()); }
    }
}
