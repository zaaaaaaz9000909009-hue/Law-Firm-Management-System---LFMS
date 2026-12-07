package lfms.ui;

import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lfms.dao.AuditDao;
import lfms.exception.LfmsException;
import lfms.dao.ReportDao;
import lfms.model.Enums.CaseType;
import lfms.util.Fmt;

/** الوحدة الخامسة (ب): التقارير الإحصائية (نسبة الكسب، أداء المحامين، التحصيلات) + سجل العمليات. */
public class ReportsPanel extends JPanel implements Refreshable {
    private final ReportDao dao = new ReportDao();
    private final AuditDao audit = new AuditDao();
    private final StatCard win = new StatCard("نسبة القضايا المكسوبة", "reports", Theme.SUCCESS, Theme.SUCCESS_BG);
    private final StatCard inv = new StatCard("إجمالي الفواتير (د.ل)", "documents", Theme.INFO, Theme.INFO_BG);
    private final StatCard paid = new StatCard("المحصّل (د.ل)", "billing", Theme.SUCCESS, Theme.SUCCESS_BG);
    private final StatCard rest = new StatCard("المتبقي (د.ل)", "alert", Theme.DANGER, Theme.DANGER_BG);
    private final DefaultTableModel lawyers = UI.model("المحامي", "إجمالي القضايا", "جارية", "مكسوبة", "خاسرة", "نسبة الكسب");
    private final DefaultTableModel finance = UI.model("الموكل", "إجمالي الفواتير (د.ل)", "المحصّل (د.ل)", "المتبقي (د.ل)");
    private final DefaultTableModel types = UI.model("نوع القضية", "العدد");
    private final DefaultTableModel logs = UI.model("الوقت", "المستخدم", "العملية", "التفاصيل");

    /**
     * ينشئ كائن ReportsPanel.
     */
    public ReportsPanel() {
        super(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(win); stats.add(inv); stats.add(paid); stats.add(rest);
        stats.setPreferredSize(new Dimension(100, 100));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UI.heading(new JLabel("التقارير"), new JLabel("إحصائيات أداء المكتب والتحصيلات المالية")), BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        SegmentedTabs tabs = new SegmentedTabs(new String[]{"أداء المحامين", "التحصيلات المالية", "القضايا حسب النوع", "سجل العمليات"},
                new JComponent[]{UI.scroll(UI.table(lawyers)), UI.scroll(UI.table(finance)), UI.scroll(UI.table(types)), UI.scroll(UI.table(logs))});
        Card card = new Card(new BorderLayout(), 0);
        card.add(tabs, BorderLayout.CENTER);
        JButton reload = new JButton("تحديث التقارير");
        reload.addActionListener(e -> refresh());
        JPanel s = new JPanel(new FlowLayout(FlowLayout.LEADING, 14, 8));
        s.setOpaque(false);
        s.add(reload);
        add(top, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
        add(s, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            int[] wl = dao.wonLost();
            int decided = wl[0] + wl[1];
            win.setValue(decided == 0 ? "-" : String.format("%.1f%%", wl[0] * 100.0 / decided));

            lawyers.setRowCount(0);
            for (Object[] r : dao.lawyerPerformance()) {
                int total = n(r[1]), won = n(r[3]), lost = n(r[4]);
                lawyers.addRow(new Object[]{r[0], total, n(r[2]), won, lost, (won + lost) == 0 ? "-" : String.format("%.1f%%", won * 100.0 / (won + lost))});
            }
            finance.setRowCount(0);
            BigDecimal tInv = BigDecimal.ZERO, tPaid = BigDecimal.ZERO;
            for (Object[] r : dao.financeByClient()) {
                BigDecimal i = money(r[1]), p = money(r[2]);
                tInv = tInv.add(i); tPaid = tPaid.add(p);
                finance.addRow(new Object[]{r[0], Fmt.money(i), Fmt.money(p), Fmt.money(i.subtract(p))});
            }
            inv.setValue(Fmt.money(tInv));
            paid.setValue(Fmt.money(tPaid));
            rest.setValue(Fmt.money(tInv.subtract(tPaid)));
            types.setRowCount(0);
            for (Object[] r : dao.casesByType()) types.addRow(new Object[]{CaseType.valueOf((String) r[0]), r[1]});
            logs.setRowCount(0);
            for (Object[] r : audit.recent()) logs.addRow(new Object[]{r[0], r[1], r[2], r[3]});
        } catch (LfmsException e) { UI.error(this, e.getMessage()); }
    }

    private static BigDecimal money(Object o) { return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString()); }

    private static int n(Object o) { return o == null ? 0 : ((Number) o).intValue(); }
}
