package lfms.dao;

import java.time.LocalDateTime;
import java.util.List;
import lfms.model.User;
import lfms.util.AppSession;

/** سجل العمليات (Audit Log): من فعل ماذا ومتى. */
public class AuditDao extends BaseDao {

    /**
     * يسجّل.
     *
     * @param action الإجراء المطلوب تنفيذه
     * @param details قيمة details
     */
    public static void log(String action, String details) {
        try {
            User u = AppSession.getUser();
            new AuditDao().exec("INSERT INTO audit_log(user_id,action,details,created_at) VALUES(?,?,?,?)",
                    u == null ? null : u.getId(), action, details, LocalDateTime.now());
        } catch (RuntimeException ignored) { /* التسجيل لا يجب أن يوقف العملية الأساسية */ }
    }

    /**
     * ينفّذ العملية: recent.
     *
     * @return نتيجة العملية
     */
    public List<Object[]> recent() {
        return rows("SELECT a.created_at, COALESCE(u.full_name,'-'), a.action, COALESCE(a.details,'') FROM audit_log a "
                + "LEFT JOIN users u ON u.id=a.user_id ORDER BY a.id DESC LIMIT 200");
    }
}
