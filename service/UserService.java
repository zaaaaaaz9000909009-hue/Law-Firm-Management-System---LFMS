package lfms.service;

import java.util.List;
import lfms.dao.AuditDao;
import lfms.dao.UserDao;
import lfms.exception.ValidationException;
import lfms.model.Permission;
import lfms.model.User;
import lfms.util.PasswordPolicy;
import lfms.util.Validators;

/** إدارة حسابات المستخدمين (للمدير فقط): التحقق من المدخلات وسياسة كلمة المرور وإعادة تعيينها. */
public class UserService {
    private final UserDao dao = new UserDao();

    /** @return كل المستخدمين */
    public List<User> findAll() { return dao.findAll(); }

    /**
     * يحفظ مستخدماً جديداً أو معدّلاً.
     *
     * @param u             بيانات المستخدم
     * @param plainPassword كلمة المرور (إلزامية للجديد، وللتعديل اتركها فارغة للإبقاء)
     * @param isNew         true للإضافة
     * @throws lfms.exception.PermissionDeniedException إن لم يكن المستخدم الحالي مديراً
     * @throws ValidationException إن كانت المدخلات خاطئة أو اسم الدخول مكرراً
     */
    public void save(User u, String plainPassword, boolean isNew) {
        Guard.require(Permission.USERS_MANAGE);
        u.setUsername(Validators.required(u.getUsername(), "اسم المستخدم"));
        u.setFullName(Validators.required(u.getFullName(), "الاسم الكامل"));
        if (!u.getUsername().matches("[A-Za-z0-9_.-]{3,30}"))
            throw new ValidationException("اسم المستخدم 3 إلى 30 حرفاً إنجليزياً أو أرقاماً (يُسمح بـ _ . -)");
        Validators.emailIfPresent(u.getEmail());
        boolean pwGiven = plainPassword != null && !plainPassword.isEmpty();
        if (isNew || pwGiven) PasswordPolicy.check(plainPassword, u.getUsername());
        User existing = dao.findByUsername(u.getUsername());
        if (existing != null && existing.getId() != u.getId()) throw new ValidationException("اسم المستخدم مستخدم من قبل");
        if (isNew) dao.insert(u, plainPassword); else dao.update(u, plainPassword);
        AuditDao.log(isNew ? "إضافة مستخدم" : "تعديل مستخدم", u.getUsername() + " (" + u.getRole().name() + ")");
    }
}
