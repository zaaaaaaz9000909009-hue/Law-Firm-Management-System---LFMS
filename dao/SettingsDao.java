package lfms.dao;

/** إعدادات مشتركة بين كل الأجهزة تُحفظ في القاعدة (جدول app_settings)، مثل مفتاح تشفير البيانات الحساسة. */
public class SettingsDao extends BaseDao {

    /**
     * @param key اسم الإعداد
     * @return قيمته أو null إن لم يوجد
     */
    public String get(String key) { return one("SELECT svalue FROM app_settings WHERE skey=?", rs -> rs.getString(1), key); }

    /**
     * يحفظ القيمة فقط إن لم يكن الإعداد موجوداً (آمن عند تشغيل جهازين معاً لأول مرة).
     *
     * @param key   اسم الإعداد
     * @param value قيمته
     * @return true إن أُضيف الآن، false إن كان موجوداً
     */
    public boolean putIfAbsent(String key, String value) {
        try {
            exec("INSERT INTO app_settings(skey,svalue) VALUES(?,?)", key, value);
            return true;
        } catch (DataException e) {
            return false;   // أضافه جهاز آخر قبلنا
        }
    }
}
