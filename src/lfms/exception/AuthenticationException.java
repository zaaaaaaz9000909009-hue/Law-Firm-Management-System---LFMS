package lfms.exception;

/** فشل تسجيل الدخول: بيانات خاطئة، حساب معطّل أو مقفل مؤقتاً. */
public class AuthenticationException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** @param message سبب رفض الدخول */
    public AuthenticationException(String message) { super(message); }
}
