package lfms.exception;

/** مخالفة قاعدة عمل (مثل: دفعة أكبر من المتبقي على الفاتورة). */
public class BusinessRuleException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** @param message وصف القاعدة المخالفة */
    public BusinessRuleException(String message) { super(message); }
}
