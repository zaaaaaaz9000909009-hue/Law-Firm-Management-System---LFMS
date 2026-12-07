package lfms.service;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import lfms.dao.AuditDao;
import lfms.dao.PermissionDao;
import lfms.model.Permission;
import lfms.model.Permissions;
import lfms.model.Role;

/** تحميل الصلاحيات من القاعدة عند تسجيل الدخول وحفظ ما يعدّله المدير. */
public class PermissionService {
    private final PermissionDao dao = new PermissionDao();

    /** يقرأ التعديلات المحفوظة ويطبقها فوق القيم الافتراضية */
    public void reload() {
        Permissions.applyDefaults();
        Map<Role, Set<Permission>> saved = new EnumMap<>(Role.class);
        for (String[] r : dao.loadAll()) {
            try {
                Role role = Role.valueOf(r[0]);
                Permission p = Permission.valueOf(r[1]);
                if (!saved.containsKey(role)) saved.put(role, EnumSet.noneOf(Permission.class));
                if ("1".equals(r[2])) saved.get(role).add(p);
            } catch (IllegalArgumentException ignored) { /* صلاحية قديمة لم تعد موجودة */ }
        }
        for (Map.Entry<Role, Set<Permission>> e : saved.entrySet()) Permissions.set(e.getKey(), e.getValue());
    }

    /**
     * يحفظ.
     *
     * @param role دور المستخدم
     * @param allowed الصلاحيات المسموحة
     */
    public void save(Role role, Set<Permission> allowed) {
        Guard.require(Permission.PERMISSIONS_MANAGE);
        dao.save(role, allowed);
        Permissions.set(role, allowed);
        AuditDao.log("تعديل الصلاحيات", role + ": " + allowed.size() + " صلاحية");
    }

    /**
     * يعيد ضبط to defaults.
     *
     * @param role دور المستخدم
     */
    public void resetToDefaults(Role role) {
        Guard.require(Permission.PERMISSIONS_MANAGE);
        dao.clear(role);
        Permissions.set(role, Permissions.defaults(role));
        AuditDao.log("استعادة الصلاحيات الافتراضية", role.toString());
    }
}
