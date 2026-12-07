package lfms.model;

import static lfms.model.Permission.*;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * مصفوفة الصلاحيات الحالية (دور × صلاحية) محفوظة في الذاكرة.
 * تبدأ بالقيم الافتراضية، ثم تُطبَّق فوقها التعديلات المحفوظة في قاعدة البيانات (انظر PermissionService).
 * المدير يملك كل الصلاحيات دائماً حتى لا يُغلق على نفسه.
 */
public final class Permissions {
    private static final Map<Role, Set<Permission>> current = new EnumMap<>(Role.class);

    static { applyDefaults(); }

    private Permissions() { }

    /**
     * القيم الافتراضية لكل دور
     *
     * @param r قيمة r
     * @return نتيجة العملية
     */
    public static Set<Permission> defaults(Role r) {
        switch (r) {
            case MANAGING_ATTORNEY:
                return EnumSet.allOf(Permission.class);
            case ASSOCIATE:
                return EnumSet.of(CLIENTS_VIEW, CASES_PROGRESS, SESSIONS_MANAGE, SESSIONS_DECIDE, DOCUMENTS_UPLOAD, TIME_LOG);
            default: // SECRETARY
                return EnumSet.of(CLIENTS_VIEW, CLIENTS_EDIT, CASES_VIEW_ALL, CASES_CREATE, CASES_EDIT, SESSIONS_MANAGE,
                        DOCUMENTS_UPLOAD, BILLING_VIEW, INVOICES_ISSUE, PAYMENTS_RECORD);
        }
    }

    /**
     * يطبّق defaults.
     */
    public static synchronized void applyDefaults() {
        for (Role r : Role.values()) current.put(r, defaults(r));
    }

    /**
     * تطبيق صلاحيات دور محدد (للمحامي والسكرتير فقط)
     *
     * @param r قيمة r
     * @param allowed الصلاحيات المسموحة
     */
    public static synchronized void set(Role r, Set<Permission> allowed) {
        if (r == Role.MANAGING_ATTORNEY) return;
        current.put(r, allowed.isEmpty() ? EnumSet.noneOf(Permission.class) : EnumSet.copyOf(allowed));
    }

    /**
     * يتحقق من وجود.
     *
     * @param r قيمة r
     * @param p الكائن أو المعامل المطلوب
     * @return true إن تحقق الشرط
     */
    public static synchronized boolean has(Role r, Permission p) {
        return r == Role.MANAGING_ATTORNEY || current.get(r).contains(p);
    }

    /**
     * ينفّذ العملية: of.
     *
     * @param r قيمة r
     * @return نتيجة العملية
     */
    public static synchronized Set<Permission> of(Role r) {
        Set<Permission> s = EnumSet.noneOf(Permission.class);
        s.addAll(r == Role.MANAGING_ATTORNEY ? EnumSet.allOf(Permission.class) : current.get(r));
        return s;
    }

    /**
     * ينفّذ العملية: all.
     *
     * @return نتيجة العملية
     */
    public static Permission[] all() { return Permission.values(); }

    @Override public String toString() { return Arrays.toString(Permission.values()); }
}
