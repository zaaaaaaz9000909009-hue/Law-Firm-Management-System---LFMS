package lfms.util;

import java.math.BigDecimal;
import lfms.exception.ValidationException;

/** فحوصات إدخال مشتركة بين الخدمات؛ كلها ترمي {@link ValidationException} برسالة عربية. */
public final class Validators {
    private Validators() { }

    /**
     * @param v     النص
     * @param field اسم الحقل لرسالة الخطأ
     * @return النص بعد حذف الفراغات الزائدة
     * @throws ValidationException إن كان فارغاً
     */
    public static String required(String v, String field) {
        if (v == null || v.trim().isEmpty()) throw new ValidationException("الحقل مطلوب: " + field);
        return v.trim();
    }

    /**
     * @param email البريد؛ الفارغ مقبول لأن الحقل اختياري
     * @throws ValidationException إن لم يكن بصيغة بريد صحيحة
     */
    public static void emailIfPresent(String email) {
        if (email != null && !email.trim().isEmpty() && !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new ValidationException("صيغة البريد الإلكتروني غير صحيحة");
    }

    /**
     * @param v     المبلغ
     * @param field اسم الحقل
     * @throws ValidationException إن كان سالباً
     */
    public static void nonNegative(BigDecimal v, String field) {
        if (v != null && v.signum() < 0) throw new ValidationException("القيمة لا يجوز أن تكون سالبة: " + field);
    }
}
