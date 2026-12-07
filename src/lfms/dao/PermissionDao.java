package lfms.dao;

import java.util.List;
import java.util.Set;
import lfms.model.Permission;
import lfms.model.Role;

/** حفظ وقراءة تعديلات الصلاحيات (جدول role_permissions). */
public class PermissionDao extends BaseDao {

    /**
     * كل الصفوف المحفوظة: {الدور، الصلاحية، مسموح؟}
     *
     * @return نتيجة العملية
     */
    public List<String[]> loadAll() {
        return list("SELECT role, permission, allowed FROM role_permissions",
                rs -> new String[]{rs.getString(1), rs.getString(2), String.valueOf(rs.getInt(3))});
    }

    /**
     * يستبدل صلاحيات دور بالكامل
     *
     * @param role دور المستخدم
     * @param allowed الصلاحيات المسموحة
     */
    public void save(Role role, Set<Permission> allowed) {
        inTransaction(tx -> {      // معاملة واحدة: لا تبقى صلاحيات الدور ناقصة إن انقطع الاتصال في المنتصف
            tx.update("DELETE FROM role_permissions WHERE role=?", role);
            for (Permission p : Permission.values())
                tx.insert("INSERT INTO role_permissions(role,permission,allowed) VALUES(?,?,?)", role, p, allowed.contains(p));
            return null;
        });
    }

    /**
     * يمسح.
     *
     * @param role دور المستخدم
     */
    public void clear(Role role) { exec("DELETE FROM role_permissions WHERE role=?", role); }
}
