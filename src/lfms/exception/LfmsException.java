package lfms.exception;

/**
 * الاستثناء الأساس لكل أخطاء المنظومة (غير مفحوص Unchecked). كل رسائله عربية مفهومة للمستخدم،
 * وتُعرض كما هي في الواجهة. الفئات الابنة تحدد نوع الخطأ فيعالج كل مكان ما يخصه (Inheritance).
 */
public class LfmsException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** @param message رسالة الخطأ المعروضة للمستخدم */
    public LfmsException(String message) { super(message); }

    /**
     * @param message رسالة الخطأ المعروضة للمستخدم
     * @param cause   السبب التقني الأصلي
     */
    public LfmsException(String message, Throwable cause) { super(message, cause); }
}
