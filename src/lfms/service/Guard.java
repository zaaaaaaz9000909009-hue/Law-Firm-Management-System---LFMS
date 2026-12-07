package lfms.service;

import lfms.exception.AuthenticationException;
import lfms.exception.PermissionDeniedException;
import lfms.model.Permission;
import lfms.model.User;
import lfms.util.AppSession;

/**
 * حارس الصلاحيات في طبقة الخدمات: يمنع تنفيذ العملية حتى لو تجاوز أحدهم الواجهة.
 * (الواجهة تُخفي الأزرار، وهذا الصنف هو الحماية الحقيقية.)
 */
public final class Guard {
    private Guard() { }

    /**
     * @return المستخدم الحالي
     * @throws AuthenticationException إن لم يسجّل أحد الدخول
     */
    public static User currentUser() {
        User u = AppSession.getUser();
        if (u == null) throw new AuthenticationException("يجب تسجيل الدخول أولاً");
        return u;
    }

    /**
     * @param p الصلاحية المطلوبة
     * @throws PermissionDeniedException إن لم يملكها المستخدم الحالي
     */
    public static void require(Permission p) {
        if (!currentUser().getRole().can(p))
            throw new PermissionDeniedException("ليست لديك صلاحية تنفيذ هذه العملية (" + p.getLabel() + ")");
    }
}
