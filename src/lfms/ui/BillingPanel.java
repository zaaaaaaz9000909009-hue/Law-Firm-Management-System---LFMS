package lfms.ui;

import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lfms.dao.BillingDao;
import lfms.dao.CaseDao;
import lfms.model.*;
import lfms.service.BillingService;
import lfms.util.Fmt;

/** الوحدة الرابعة: حساب الأتعاب وإصدار الفواتير وسجل الدفعات. */
public class BillingPanel extends AbstractCrudPanel {
    private final BillingDao dao = new BillingDao();
    private final CaseDao caseDao = new CaseDao();
    private final BillingService service = new BillingService();
    private List<Invoice> rows = new ArrayList<>();

    /**
     * ينشئ كائن BillingPanel.
     */
    public BillingPanel() {
        super(true, "رقم الفاتورة", "القضية", "الموكل", "التاريخ", "الأتعاب", "المصاريف", "الإجمالي", "المدفوع", "المتبقي", "الحالة");
        setHeading("الفواتير والدفعات", "الأتعاب والمصاريف القضائية وسجل الدفعات والإيصالات");
        Role r = user.getRole();
        if (r.canIssueInvoices()) addAction("فاتورة جديدة", this::onNew);
        addAction("عرض / طباعة الفاتورة", this::onView);
        if (r.canRecordPayments()) addAction("تسجيل دفعة", this::onPay);
    }

    @Override
    protected void reload(String q) {
        rows = dao.search(q, user);
        model.setRowCount(0);
        for (Invoice i : rows)
            model.addRow(new Object[]{i.getInvoiceNumber(), i.getCaseNumber(), i.getClientName(), Fmt.d(i.getIssueDate()),
                    Fmt.money(i.getFeeAmount()), Fmt.money(i.getExpensesAmount()), Fmt.money(i.getTotal()),
                    Fmt.money(i.getPaid()), Fmt.money(i.getBalance()), i.getStatus()});
    }

    /** إصدار فاتورة: الأتعاب تُحتسب تلقائياً حسب نوع أتعاب القضية (Strategy) ثم تُضاف المصاريف القضائية */
    private void onNew() {
        List<LegalCase> cases = caseDao.search("", user);
        if (cases.isEmpty()) { UI.error(this, "لا توجد قضايا"); return; }
        JComboBox<LegalCase> caseBox = new JComboBox<>(cases.toArray(new LegalCase[0]));
        JTextField fee = new JTextField();
        JLabel feeInfo = new JLabel();
        JTextField notes = new JTextField();
        List<InvoiceItem> expenses = new ArrayList<>();
        DefaultTableModel em = UI.model("البيان", "المبلغ");
        JTable et = UI.table(em);

        Runnable calc = () -> {
            LegalCase c = (LegalCase) caseBox.getSelectedItem();
            fee.setText(service.suggestedFee(c).toPlainString());
            feeInfo.setText(c.getFeeType() + ": " + service.feeDescription(c));
        };
        caseBox.addActionListener(e -> calc.run());
        calc.run();

        JButton add = new JButton("إضافة مصروف قضائي");
        JButton del = new JButton("حذف المصروف");
        add.addActionListener(e -> {
            FormDialog x = new FormDialog(this, "مصروف قضائي");
            JTextField desc = new JTextField();
            JTextField amt = new JTextField();
            x.addRow("البيان (رسوم، تصوير، ...)", desc);
            x.addRow("المبلغ", amt);
            x.setValidator(() -> {
                BigDecimal a = UI.parseMoney(amt.getText());
                return desc.getText().trim().isEmpty() ? "البيان مطلوب" : (a == null || a.signum() <= 0) ? "المبلغ غير صحيح" : null;
            });
            if (!x.open()) return;
            InvoiceItem it = new InvoiceItem();
            it.setDescription(desc.getText().trim());
            it.setExpense(true);
            it.setAmount(UI.parseMoney(amt.getText()));
            expenses.add(it);
            em.addRow(new Object[]{it.getDescription(), Fmt.money(it.getAmount())});
        });
        del.addActionListener(e -> {
            int r = et.getSelectedRow();
            if (r >= 0) { int k = et.convertRowIndexToModel(r); expenses.remove(k); em.removeRow(k); }
        });
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        btns.add(add);
        btns.add(del);
        JScrollPane sp = new JScrollPane(et);
        sp.setPreferredSize(new Dimension(300, 110));

        FormDialog d = new FormDialog(this, "فاتورة جديدة");
        d.addRow("القضية", caseBox);
        d.addRow("طريقة احتساب الأتعاب", feeInfo);
        d.addRow("الأتعاب (قابلة للتعديل)", fee);
        d.addRow("المصاريف القضائية", sp);
        d.addRow("", btns);
        d.addRow("ملاحظات", notes);
        d.setValidator(() -> UI.parseMoney(fee.getText()) == null ? "قيمة الأتعاب غير صحيحة" : null);
        if (!d.open()) return;
        Invoice inv = service.createInvoice((LegalCase) caseBox.getSelectedItem(), UI.parseMoney(fee.getText()), expenses, notes.getText().trim());
        UI.info(this, "تم إصدار الفاتورة رقم: " + inv.getInvoiceNumber() + "\nالإجمالي: " + Fmt.money(inv.getTotal()));
        refresh();
    }

    private void onPay() {
        int i = selected();
        if (i < 0) return;
        Invoice inv = rows.get(i);
        if (inv.getBalance().signum() <= 0) { UI.info(this, "الفاتورة مسددة بالكامل"); return; }
        FormDialog d = new FormDialog(this, "تسجيل دفعة - " + inv.getInvoiceNumber());
        JTextField amount = new JTextField(inv.getBalance().toPlainString());
        JComboBox<String> method = new JComboBox<>(new String[]{"نقداً", "تحويل مصرفي", "شيك"});
        d.addRow("المتبقي", new JLabel(Fmt.money(inv.getBalance())));
        d.addRow("المبلغ المقبوض", amount);
        d.addRow("طريقة الدفع", method);
        d.setValidator(() -> UI.parseMoney(amount.getText()) == null ? "المبلغ غير صحيح" : null);
        if (!d.open()) return;
        Payment p = service.addPayment(inv, UI.parseMoney(amount.getText()), (String) method.getSelectedItem());
        UI.info(this, "تم تسجيل الدفعة. رقم الإيصال: " + p.getReceiptNumber());
        refresh();
    }

    /** عرض تفاصيل الفاتورة مع إمكانية الطباعة */
    private void onView() {
        int i = selected();
        if (i < 0) return;
        showInvoice(this, rows.get(i), dao);
    }

    /**
     * عرض الفاتورة بتصميم ورقة فاتورة (بنود + إجماليات + دفعات) مع إمكانية الطباعة
     *
     * @param parent النافذة أو المكوّن الأب
     * @param inv الفاتورة
     * @param dao قيمة dao
     */
    public static void showInvoice(Component parent, Invoice inv, BillingDao dao) {
        List<InvoiceItem> items = dao.items(inv.getId());
        List<Payment> pays = dao.payments(inv.getId());

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));

        JLabel title = new JLabel("فاتورة رقم " + inv.getInvoiceNumber());
        title.setFont(Theme.H1);
        title.setForeground(Theme.NAVY);
        Color[] st = Tables.statusColors(inv.getStatus());
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(title, BorderLayout.LINE_START);
        head.add(new Pill(inv.getStatus().toString(), st[0], st[1]), BorderLayout.LINE_END);

        JPanel meta = new JPanel(new GridLayout(1, 3, 12, 0));
        meta.setOpaque(false);
        meta.add(metaCell("التاريخ", Fmt.d(inv.getIssueDate())));
        meta.add(metaCell("القضية", inv.getCaseNumber()));
        meta.add(metaCell("الموكل", inv.getClientName()));
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(head, BorderLayout.NORTH);
        top.add(meta, BorderLayout.CENTER);

        DefaultTableModel im = UI.model("البند", "النوع", "المبلغ (د.ل)");
        for (InvoiceItem it : items) im.addRow(new Object[]{it.getDescription(), it.isExpense() ? "مصروف قضائي" : "أتعاب", Fmt.money(it.getAmount())});
        JScrollPane isp = UI.scroll(UI.table(im));
        isp.setBorder(new RoundedBorder(12, 1, 1));
        isp.setPreferredSize(new Dimension(640, 40 + 46 * Math.max(2, Math.min(items.size(), 5))));

        JPanel totals = new JPanel(new GridLayout(5, 2, 40, 4));
        totals.setOpaque(false);
        addTotal(totals, "الأتعاب", Fmt.money(inv.getFeeAmount()), Theme.TEXT);
        addTotal(totals, "المصاريف القضائية", Fmt.money(inv.getExpensesAmount()), Theme.TEXT);
        addTotal(totals, "الإجمالي", Fmt.money(inv.getTotal()), Theme.NAVY);
        addTotal(totals, "المدفوع", Fmt.money(inv.getPaid()), Theme.SUCCESS);
        addTotal(totals, "المتبقي", Fmt.money(inv.getBalance()), Theme.DANGER);
        JPanel totWrap = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        totWrap.setOpaque(false);
        totWrap.add(totals);

        JPanel mid = new JPanel(new BorderLayout(0, 12));
        mid.setOpaque(false);
        mid.add(isp, BorderLayout.NORTH);
        JPanel low = new JPanel(new BorderLayout(0, 10));
        low.setOpaque(false);
        low.add(totWrap, BorderLayout.NORTH);
        if (!pays.isEmpty()) {
            DefaultTableModel pm = UI.model("رقم الإيصال", "التاريخ", "المبلغ (د.ل)", "الطريقة", "استلمها");
            for (Payment p : pays) pm.addRow(new Object[]{p.getReceiptNumber(), Fmt.d(p.getPayDate()), Fmt.money(p.getAmount()), p.getMethod(), p.getReceivedBy()});
            JScrollPane psp = UI.scroll(UI.table(pm));
            psp.setBorder(new RoundedBorder(12, 1, 1));
            psp.setPreferredSize(new Dimension(640, 40 + 46 * Math.min(pays.size(), 3)));
            low.add(psp, BorderLayout.CENTER);
        }
        mid.add(low, BorderLayout.CENTER);

        JDialog dlg = new JDialog(UI.window(parent), "الفاتورة " + inv.getInvoiceNumber(), Dialog.ModalityType.APPLICATION_MODAL);
        JButton print = new JButton("طباعة");
        print.putClientProperty("style", "primary");
        print.addActionListener(e -> {
            JTextArea a = new JTextArea(printText(inv, items, pays));
            a.applyComponentOrientation(UI.RTL);
            try { a.print(); } catch (Exception ex) { UI.error(dlg, "تعذرت الطباعة: " + ex.getMessage()); }
        });
        JButton close = new JButton("إغلاق");
        close.addActionListener(e -> dlg.dispose());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        btns.setOpaque(false);
        btns.add(print);
        btns.add(close);

        root.add(top, BorderLayout.NORTH);
        root.add(mid, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.pack();
        dlg.setLocationRelativeTo(UI.window(parent));
        dlg.applyComponentOrientation(UI.RTL);
        dlg.setVisible(true);
    }

    private static JPanel metaCell(String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.SMALL);
        l.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.BOLD);
        v.setForeground(Theme.TEXT);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setBackground(new Color(0xF8FAFC));
        p.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(12, 1, 1), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        p.add(l);
        p.add(v);
        return p;
    }

    private static void addTotal(JPanel p, String label, String value, Color c) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT);
        l.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.BOLD);
        v.setForeground(c);
        p.add(l);
        p.add(v);
    }

    private static String printText(Invoice inv, List<InvoiceItem> items, List<Payment> pays) {
        StringBuilder sb = new StringBuilder();
        sb.append("مكتب المحاماة - فاتورة رقم ").append(inv.getInvoiceNumber()).append("\n");
        sb.append("التاريخ: ").append(Fmt.d(inv.getIssueDate())).append("\n");
        sb.append("القضية: ").append(inv.getCaseNumber()).append("      الموكل: ").append(inv.getClientName()).append("\n");
        sb.append("----------------------------------------------\n");
        for (InvoiceItem it : items)
            sb.append(it.isExpense() ? " [مصروف] " : " [أتعاب] ").append(it.getDescription()).append("  :  ").append(Fmt.money(it.getAmount())).append("\n");
        sb.append("----------------------------------------------\n");
        sb.append("الإجمالي: ").append(Fmt.money(inv.getTotal())).append("\nالمدفوع: ").append(Fmt.money(inv.getPaid()))
                .append("\nالمتبقي: ").append(Fmt.money(inv.getBalance())).append("   (").append(inv.getStatus()).append(")\n");
        for (Payment p : pays)
            sb.append(" ").append(p.getReceiptNumber()).append(" | ").append(Fmt.d(p.getPayDate())).append(" | ").append(Fmt.money(p.getAmount())).append("\n");
        return sb.toString();
    }
}
