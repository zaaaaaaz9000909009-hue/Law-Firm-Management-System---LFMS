package lfms.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lfms.model.*;
import lfms.model.Enums.InvoiceStatus;
import lfms.util.DB;

/** الفواتير والدفعات وساعات العمل. العمليات المركبة تتم داخل Transaction لضمان سلامة الحسابات. */
public class BillingDao extends BaseDao {

    private final RowMapper<Invoice> invoiceMapper = rs -> {
        Invoice i = new Invoice();
        i.setId(rs.getInt("id"));
        i.setInvoiceNumber(rs.getString("invoice_number"));
        i.setCaseId(rs.getInt("case_id"));
        i.setCaseNumber(rs.getString("case_number"));
        i.setClientId(rs.getInt("client_id"));
        i.setClientName(rs.getString("client_name"));
        i.setIssueDate(date(rs, "issue_date"));
        i.setFeeAmount(rs.getBigDecimal("fee_amount"));
        i.setExpensesAmount(rs.getBigDecimal("expenses_amount"));
        i.setTotal(rs.getBigDecimal("total"));
        i.setPaid(rs.getBigDecimal("paid"));
        i.setStatus(InvoiceStatus.valueOf(rs.getString("status")));
        i.setNotes(rs.getString("notes"));
        return i;
    };

    /**
     * يبحث عن.
     *
     * @param q نص البحث
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @return نتيجة العملية
     */
    public List<Invoice> search(String q, User viewer) {
        String l = "%" + q + "%";
        List<Object> p = new ArrayList<>();
        p.add(l); p.add(l); p.add(l);
        String sql = "SELECT i.*, c.case_number, cl.full_name AS client_name, "
                + "COALESCE((SELECT SUM(p.amount) FROM payments p WHERE p.invoice_id=i.id),0) AS paid "
                + "FROM invoices i JOIN cases c ON c.id=i.case_id JOIN clients cl ON cl.id=i.client_id "
                + "WHERE (i.invoice_number LIKE ? OR c.case_number LIKE ? OR cl.full_name LIKE ?)" + scope(viewer, "c", p)
                + " ORDER BY i.id DESC";
        return list(sql, invoiceMapper, p.toArray());
    }

    /**
     * ينفّذ العملية: items.
     *
     * @param invoiceId رقم الفاتورة
     * @return نتيجة العملية
     */
    public List<InvoiceItem> items(int invoiceId) {
        return list("SELECT * FROM invoice_items WHERE invoice_id=? ORDER BY id", rs -> {
            InvoiceItem it = new InvoiceItem();
            it.setId(rs.getInt("id"));
            it.setDescription(rs.getString("description"));
            it.setExpense(rs.getBoolean("is_expense"));
            it.setAmount(rs.getBigDecimal("amount"));
            return it;
        }, invoiceId);
    }

    /**
     * ينفّذ العملية: payments.
     *
     * @param invoiceId رقم الفاتورة
     * @return نتيجة العملية
     */
    public List<Payment> payments(int invoiceId) {
        return list("SELECT * FROM payments WHERE invoice_id=? ORDER BY id", rs -> {
            Payment p = new Payment();
            p.setId(rs.getInt("id"));
            p.setInvoiceId(rs.getInt("invoice_id"));
            p.setAmount(rs.getBigDecimal("amount"));
            p.setPayDate(date(rs, "pay_date"));
            p.setMethod(rs.getString("method"));
            p.setReceiptNumber(rs.getString("receipt_number"));
            p.setReceivedBy(rs.getString("received_by"));
            return p;
        }, invoiceId);
    }

    /**
     * إنشاء فاتورة مع بنودها في معاملة واحدة (إما تنجح كلها أو تُلغى كلها)
     *
     * @param inv الفاتورة
     * @param markHoursBilled true لتعليم ساعات العمل كمفوترة
     * @return نتيجة العملية
     */
    public int createInvoice(Invoice inv, boolean markHoursBilled) {
        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                int id = runInsert(c, "INSERT INTO invoices(invoice_number,case_id,client_id,issue_date,fee_amount,expenses_amount,total,status,notes) VALUES(?,?,?,?,?,?,?,?,?)",
                        "TMP-" + System.nanoTime(), inv.getCaseId(), inv.getClientId(), inv.getIssueDate(),
                        inv.getFeeAmount(), inv.getExpensesAmount(), inv.getTotal(), InvoiceStatus.UNPAID, inv.getNotes());
                String num = "INV-" + inv.getIssueDate().getYear() + "-" + String.format("%04d", id);
                runInsert(c, "UPDATE invoices SET invoice_number=? WHERE id=?", num, id);
                for (InvoiceItem it : inv.getItems())
                    runInsert(c, "INSERT INTO invoice_items(invoice_id,description,is_expense,amount) VALUES(?,?,?,?)",
                            id, it.getDescription(), it.isExpense(), it.getAmount());
                if (markHoursBilled)
                    runInsert(c, "UPDATE time_entries SET invoice_id=? WHERE case_id=? AND invoice_id IS NULL", id, inv.getCaseId());
                c.commit();
                inv.setId(id);
                inv.setInvoiceNumber(num);
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) { throw new DataException(e); }
    }

    /**
     * تسجيل دفعة وتحديث حالة الفاتورة (مسددة / جزئياً) في معاملة واحدة
     *
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    public int addPayment(Payment p) {
        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                int id = runInsert(c, "INSERT INTO payments(invoice_id,amount,pay_date,method,receipt_number,received_by) VALUES(?,?,?,?,?,?)",
                        p.getInvoiceId(), p.getAmount(), p.getPayDate(), p.getMethod(), "TMP-" + System.nanoTime(), p.getReceivedBy());
                String receipt = "RC-" + p.getPayDate().getYear() + "-" + String.format("%04d", id);
                runInsert(c, "UPDATE payments SET receipt_number=? WHERE id=?", receipt, id);
                BigDecimal paid = scalar(c, "SELECT COALESCE(SUM(amount),0) FROM payments WHERE invoice_id=?", p.getInvoiceId());
                BigDecimal total = scalar(c, "SELECT total FROM invoices WHERE id=?", p.getInvoiceId());
                InvoiceStatus st = paid.compareTo(total) >= 0 ? InvoiceStatus.PAID : InvoiceStatus.PARTIAL;
                runInsert(c, "UPDATE invoices SET status=? WHERE id=?", st, p.getInvoiceId());
                c.commit();
                p.setId(id);
                p.setReceiptNumber(receipt);
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) { throw new DataException(e); }
    }

    // ---------- ساعات العمل ----------
    /**
     * يضيف time.
     *
     * @param t النص أو النوع
     * @return نتيجة العملية
     */
    public int addTime(TimeEntry t) {
        return exec("INSERT INTO time_entries(case_id,user_id,work_date,hours,description) VALUES(?,?,?,?,?)",
                t.getCaseId(), t.getUserId(), t.getWorkDate(), t.getHours(), t.getDescription());
    }

    /**
     * ينفّذ العملية: unbilled hours.
     *
     * @param caseId رقم القضية
     * @return نتيجة العملية
     */
    public BigDecimal unbilledHours(int caseId) {
        BigDecimal h = one("SELECT COALESCE(SUM(hours),0) FROM time_entries WHERE case_id=? AND invoice_id IS NULL",
                rs -> rs.getBigDecimal(1), caseId);
        return h == null ? BigDecimal.ZERO : h;
    }

    // ---------- أدوات داخلية لتنفيذ SQL على اتصال واحد ----------
    private int runInsert(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            int n = ps.executeUpdate();
            return sql.trim().toUpperCase().startsWith("INSERT") ? lastId(c) : n;
        }
    }

    private BigDecimal scalar(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }
}
