package lfms.dao;

import java.util.List;

/** استعلامات التقارير الإحصائية (تجميع GROUP BY). */
public class ReportDao extends BaseDao {

    /**
     * [مكسوبة, خاسرة]
     *
     * @return نتيجة العملية
     */
    public int[] wonLost() {
        List<Object[]> l = rows("SELECT COALESCE(SUM(status='WON'),0), COALESCE(SUM(status='LOST'),0) FROM cases");
        if (l.isEmpty() || l.get(0)[0] == null) return new int[]{0, 0};
        Object[] r = l.get(0);
        return new int[]{((Number) r[0]).intValue(), ((Number) r[1]).intValue()};
    }

    /**
     * أداء المحامين: الاسم، الإجمالي، الجارية، المكسوبة، الخاسرة
     *
     * @return نتيجة العملية
     */
    public List<Object[]> lawyerPerformance() {
        return rows("SELECT u.full_name, COUNT(c.id), COALESCE(SUM(c.status='OPEN'),0), COALESCE(SUM(c.status='WON'),0), COALESCE(SUM(c.status='LOST'),0) "
                + "FROM users u LEFT JOIN cases c ON c.lawyer_id=u.id WHERE u.role IN ('ASSOCIATE','MANAGING_ATTORNEY') GROUP BY u.id, u.full_name");
    }

    /**
     * التحصيلات حسب الموكل: الاسم، إجمالي الفواتير، المحصّل
     *
     * @return نتيجة العملية
     */
    public List<Object[]> financeByClient() {
        return rows("SELECT cl.full_name, COALESCE(SUM(i.total),0), COALESCE(SUM(p.paid),0) FROM clients cl "
                + "JOIN invoices i ON i.client_id=cl.id "
                + "LEFT JOIN (SELECT invoice_id, SUM(amount) AS paid FROM payments GROUP BY invoice_id) p ON p.invoice_id=i.id "
                + "GROUP BY cl.id, cl.full_name");
    }

    /**
     * ينفّذ العملية: cases by type.
     *
     * @return نتيجة العملية
     */
    public List<Object[]> casesByType() {
        return rows("SELECT case_type, COUNT(*) FROM cases GROUP BY case_type");
    }
}
