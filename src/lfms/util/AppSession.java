package lfms.util;

import lfms.model.User;

/** يحتفظ بالمستخدم الحالي الذي سجل الدخول (Singleton بسيط). */
public final class AppSession {
    private static User user;
    private AppSession() { }
    /**
     * يعيد user.
     *
     * @return قيمة user
     */
    public static User getUser() { return user; }
    /**
     * يضبط user.
     *
     * @param u المستخدم
     */
    public static void setUser(User u) { user = u; }
    /**
     * يمسح.
     */
    public static void clear() { user = null; }
}
