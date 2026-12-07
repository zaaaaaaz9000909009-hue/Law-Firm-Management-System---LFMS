package lfms.exception;

/** السجل عُدّل من مستخدم آخر بعد أن قرأته (القفل المتفائل Optimistic Locking): أعد التحميل ثم حاول مجدداً. */
public class StaleDataException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** ينشئ الاستثناء برسالة جاهزة */
    public StaleDataException() {
        super("تم تعديل هذا السجل من مستخدم آخر أثناء عملك عليه. اضغط تحديث ثم أعد المحاولة.");
    }
}
