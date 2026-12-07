package lfms.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lfms.exception.StaleDataException;
import lfms.model.Role;
import lfms.model.User;
import lfms.util.DB;

/**
 * الفئة الأساس لكل DAO (Inheritance): تحتوي الكود المشترك لتنفيذ استعلامات SQL
 * حتى لا نكرره في كل فئة. الفئات الابنة تكتب الـ SQL فقط.
 */
abstract class BaseDao {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** تحويل صف من ResultSet إلى كائن (Functional Interface) */
    protected interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    /**
     * ينفّذ العملية: conv.
     *
     * @param o قيمة o
     * @return نتيجة العملية
     */
    protected static Object conv(Object o) {
        if (o instanceof Enum) return ((Enum<?>) o).name();
        // SQLite لا يملك أنواع تاريخ: نخزّن التواريخ نصوصاً ISO فتعمل المقارنات والترتيب مباشرة
        if (o instanceof LocalDate) return o.toString();                                   // 2026-11-03
        if (o instanceof LocalDateTime) return ((LocalDateTime) o).format(DT);             // 2026-11-03 09:00:00
        if (o instanceof BigDecimal) return ((BigDecimal) o).toPlainString();
        if (o instanceof Boolean) return ((Boolean) o) ? 1 : 0;
        return o;
    }

    /**
     * ينفّذ العملية: bind.
     *
     * @param ps قيمة ps
     * @param p الكائن أو المعامل المطلوب
     */
    protected static void bind(PreparedStatement ps, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, conv(p[i]));
    }

    /**
     * تنفيذ SELECT وإرجاع قائمة كائنات
     *
     * @param sql أمر SQL مع علامات ?
     * @param m المعامل
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    protected <T> List<T> list(String sql, RowMapper<T> m, Object... p) {
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<>();
                while (rs.next()) out.add(m.map(rs));
                return out;
            }
        } catch (SQLException e) { throw new DataException(e); }
    }

    /**
     * ينفّذ العملية: one.
     *
     * @param sql أمر SQL مع علامات ?
     * @param m المعامل
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    protected <T> T one(String sql, RowMapper<T> m, Object... p) {
        List<T> l = list(sql, m, p);
        return l.isEmpty() ? null : l.get(0);
    }

    /**
     * تنفيذ INSERT/UPDATE/DELETE. يرجع رقم السجل الجديد للإضافة، أو عدد الصفوف المتأثرة.
     *
     * @param sql أمر SQL مع علامات ?
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    protected int exec(String sql, Object... p) {
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            int n = ps.executeUpdate();
            return sql.trim().toUpperCase().startsWith("INSERT") ? lastId(c) : n;
        } catch (SQLException e) { throw new DataException(e); }
    }

    /**
     * تنفيذ UPDATE محمي بالقفل المتفائل: يجب أن يحتوي الاستعلام الشرط {@code AND version=?} ويزيد الإصدار.
     * إن لم يتأثر أي صف فمعناه أن مستخدماً آخر عدّل السجل قبلك.
     *
     * @param sql    أمر UPDATE
     * @param p      قيم المعاملات
     * @throws StaleDataException إن كان السجل قد تغيّر
     */
    protected void execVersioned(String sql, Object... p) {
        if (exec(sql, p) == 0) throw new StaleDataException();
    }

    /** مجموعة أوامر تُنفَّذ على اتصال واحد داخل معاملة (Transaction) */
    protected interface TxWork<T> { T run(Tx tx) throws SQLException; }

    /** أداة تنفيذ داخل المعاملة؛ تُمرَّر إلى {@link TxWork} */
    protected static final class Tx {
        private final Connection c;
        private Tx(Connection c) { this.c = c; }

        /** @return رقم السجل المُضاف */
        int insert(String sql, Object... p) throws SQLException {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, p);
                ps.executeUpdate();
                return lastId(c);
            }
        }

        /** @return عدد الصفوف المتأثرة */
        int update(String sql, Object... p) throws SQLException {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, p);
                return ps.executeUpdate();
            }
        }
    }

    /**
     * ينفّذ عدة أوامر كوحدة واحدة: إما تنجح كلها (commit) أو تُلغى كلها (rollback).
     *
     * @param work الأوامر المطلوب تنفيذها
     * @param <T>  نوع النتيجة
     * @return ما ترجعه {@code work}
     */
    protected <T> T inTransaction(TxWork<T> work) {
        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                T r = work.run(new Tx(c));
                c.commit();
                return r;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) { throw new DataException(e); }
    }

    /**
     * رقم آخر سجل أُضيف على هذا الاتصال (بديل المفتاح المولّد في SQLite)
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    protected static int lastId(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet k = st.executeQuery(DB.lastIdSql())) {
            return k.next() ? k.getInt(1) : 0;
        }
    }

    /**
     * استعلام تقارير: كل صف مصفوفة قيم
     *
     * @param sql أمر SQL مع علامات ?
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    protected List<Object[]> rows(String sql, Object... p) {
        return list(sql, rs -> {
            int n = rs.getMetaData().getColumnCount();
            Object[] r = new Object[n];
            for (int i = 0; i < n; i++) r[i] = rs.getObject(i + 1);
            return r;
        }, p);
    }

    /**
     * عزل الصلاحيات على مستوى البيانات: المحامي المساعد يرى قضاياه فقط.
     * alias = اسم جدول القضايا في الاستعلام.
     *
     * @param v القيمة
     * @param alias قيمة alias
     * @param p الكائن أو المعامل المطلوب
     * @return نتيجة العملية
     */
    protected static String scope(User v, String alias, List<Object> p) {
        if (!v.getRole().canViewAllCases()) {   // بدون صلاحية "رؤية كل القضايا": قضاياه فقط
            p.add(v.getId()); p.add(v.getId());
            return " AND (" + alias + ".lawyer_id=? OR EXISTS(SELECT 1 FROM case_team t WHERE t.case_id=" + alias + ".id AND t.user_id=?))";
        }
        return "";
    }

    /**
     * ينفّذ العملية: date.
     *
     * @param rs نتيجة الاستعلام (ResultSet) عند الصف الحالي
     * @param col اسم العمود
     * @return نتيجة العملية
     */
    protected static LocalDate date(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        return (s == null || s.length() < 10) ? null : LocalDate.parse(s.substring(0, 10));
    }

    /**
     * ينفّذ العملية: date time.
     *
     * @param rs نتيجة الاستعلام (ResultSet) عند الصف الحالي
     * @param col اسم العمود
     * @return نتيجة العملية
     */
    protected static LocalDateTime dateTime(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        return (s == null || s.length() < 16) ? null : LocalDateTime.parse(s.substring(0, 16).replace(' ', 'T'));
    }

    /**
     * ينفّذ العملية: int or null.
     *
     * @param rs نتيجة الاستعلام (ResultSet) عند الصف الحالي
     * @param col اسم العمود
     * @return نتيجة العملية
     */
    protected static Integer intOrNull(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }
}
