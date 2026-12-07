package lfms.exception;

/** المستخدم الحالي لا يملك الصلاحية المطلوبة للعملية (يُفحص في طبقة الخدمات وليس في الواجهة فقط). */
public class PermissionDeniedException extends LfmsException {
    private static final long serialVersionUID = 1L;

    /** @param message وصف العملية الممنوعة */
    public PermissionDeniedException(String message) { super(message); }
}
