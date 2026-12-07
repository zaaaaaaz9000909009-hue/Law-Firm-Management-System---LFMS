package lfms.dao;

import java.sql.SQLException;
import lfms.exception.LfmsException;

/** استثناء موحد لأخطاء قاعدة البيانات برسالة عربية مفهومة للمستخدم. */
public class DataException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** SQLite يرمي SQLiteException برسالة تحتوي كلمة constraint عند مخالفة قيد (مفتاح أجنبي / تكرار) */
    private static boolean isConstraint(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        return m.contains("constraint") || m.contains("foreign key") || m.contains("unique");
    }

    /**
     * ينشئ كائن DataException.
     *
     * @param e الحدث أو الاستثناء
     */
    public DataException(SQLException e) {
        super(isConstraint(e)
                ? "تعذر تنفيذ العملية: السجل مرتبط ببيانات أخرى أو أن القيمة مكررة."
                : "خطأ في قاعدة البيانات: " + e.getMessage(), e);
    }
}
