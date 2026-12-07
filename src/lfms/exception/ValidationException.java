package lfms.exception;

/** مدخلات غير صالحة (حقل فارغ، تاريخ خاطئ، كلمة مرور ضعيفة...). */
public class ValidationException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** @param message وصف المدخل الخاطئ */
    public ValidationException(String message) { super(message); }
}
