package lfms.service;

import java.time.LocalDateTime;
import lfms.dao.AuditDao;
import lfms.dao.UserDao;
import lfms.exception.AuthenticationException;
import lfms.model.User;
import lfms.util.AppSession;
import lfms.util.PasswordPolicy;
import lfms.util.PasswordUtil;

/**
 * منطق تسجيل الدخول والخروج وتغيير كلمة المرور.
 * يقفل الحساب 5 دقائق بعد 5 محاولات فاشلة متتالية، ويرقّي تجزئة كلمات المرور القديمة تلقائياً،
 * وينشئ حساب المدير الأول عند أول تشغيل (بلا كلمات مرور افتراضية).
 */
public class AuthService {
    /** عدد المحاولات الفاشلة المتتالية قبل قفل الحساب */
    public static final int MAX_ATTEMPTS = 5;
    /** مدة القفل بالدقائق */
    public static final int LOCK_MINUTES = 5;
    private static final String BAD_CREDENTIALS = "اسم المستخدم أو كلمة المرور غير صحيحة";
    private static volatile String dummyHash;

    private final UserDao userDao = new UserDao();

    /**
     * يتحقق من بيانات الدخول ويبدأ الجلسة.
     *
     * @param username اسم المستخدم
     * @param password كلمة المرور
     * @return المستخدم الذي سُجّل دخوله
     * @throws AuthenticationException إن كانت البيانات خاطئة أو الحساب معطلاً أو مقفلاً
     * @throws lfms.exception.LfmsException عند أخطاء القاعدة
     */
    public User login(String username, String password) {
        UserDao.AuthRecord a = userDao.findAuth(username);
        if (a == null) {
            // نُجري حساب التجزئة نفسه حتى لا يُكشف وجود الحساب من زمن الاستجابة
            if (dummyHash == null) dummyHash = PasswordUtil.hash("0000000000000000", "dummy");
            PasswordUtil.verify("0000000000000000", password, dummyHash);
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        if (!a.active) throw new AuthenticationException("هذا الحساب معطّل. راجع مدير المكتب.");
        LocalDateTime now = LocalDateTime.now();
        if (a.lockedUntil != null && a.lockedUntil.isAfter(now)) {
            long mins = Math.max(1, java.time.Duration.between(now, a.lockedUntil).toMinutes() + 1);
            throw new AuthenticationException("الحساب مقفل مؤقتاً بسبب محاولات خاطئة متكررة. حاول بعد " + mins + " دقيقة.");
        }
        if (!PasswordUtil.verify(a.salt, password, a.hash)) {
            int failed = a.failedAttempts + 1;
            if (failed >= MAX_ATTEMPTS) {
                userDao.recordFailure(a.id, 0, now.plusMinutes(LOCK_MINUTES));
                AuditDao.log("قفل حساب", username);
                throw new AuthenticationException("تم قفل الحساب " + LOCK_MINUTES + " دقائق بسبب تكرار المحاولات الخاطئة.");
            }
            userDao.recordFailure(a.id, failed, null);
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        userDao.clearFailures(a.id);
        if (PasswordUtil.needsUpgrade(a.hash)) userDao.upgradeHash(a.id, password);
        User u = userDao.findById(a.id);
        AppSession.setUser(u);
        new PermissionService().reload();   // تحميل صلاحيات هذا الدور من القاعدة
        AuditDao.log("تسجيل دخول", u.getUsername());
        return u;
    }

    /** @return true إن لم يوجد أي مستخدم بعد (أول تشغيل): يجب إنشاء حساب المدير الأول */
    public boolean needsSetup() { return userDao.count() == 0; }

    /**
     * ينشئ حساب المدير الأول بكلمة مرور يختارها صاحب المكتب (لا توجد حسابات أو كلمات مرور افتراضية).
     * يعمل فقط عندما لا يوجد أي مستخدم في القاعدة.
     *
     * @param username اسم الدخول (3 إلى 30 حرفاً إنجليزياً أو أرقاماً)
     * @param fullName الاسم الكامل
     * @param password كلمة المرور (تخضع لسياسة القوة)
     * @throws lfms.exception.PermissionDeniedException إن كانت المنظومة مهيأة مسبقاً
     * @throws lfms.exception.ValidationException إن كانت المدخلات غير صالحة
     */
    public void createFirstAdmin(String username, String fullName, String password) {
        if (!needsSetup()) throw new lfms.exception.PermissionDeniedException("المنظومة مهيأة مسبقاً؛ أضف المستخدمين من شاشة المستخدمين");
        User u = new User();
        u.setUsername(lfms.util.Validators.required(username, "اسم المستخدم"));
        u.setFullName(lfms.util.Validators.required(fullName, "الاسم الكامل"));
        if (!u.getUsername().matches("[A-Za-z0-9_.-]{3,30}"))
            throw new lfms.exception.ValidationException("اسم المستخدم 3 إلى 30 حرفاً إنجليزياً أو أرقاماً (يُسمح بـ _ . -)");
        PasswordPolicy.check(password, u.getUsername());
        u.setRole(lfms.model.Role.MANAGING_ATTORNEY);
        u.setActive(true);
        userDao.insert(u, password);
        AuditDao.log("إنشاء حساب المدير الأول", u.getUsername());
    }

    /** ينهي الجلسة الحالية */
    public void logout() {
        AuditDao.log("تسجيل خروج", "");
        AppSession.clear();
    }
}
