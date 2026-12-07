package lfms.dao;

import java.time.LocalDateTime;
import java.util.List;
import lfms.model.Role;
import lfms.model.User;
import lfms.util.PasswordUtil;

/** حسابات المستخدمين: القراءة والإضافة والتعديل، وبيانات المصادقة وقفل الحساب. */
public class UserDao extends BaseDao {
    private static final String COLS = "id,username,full_name,phone,email,role,active";

    private final RowMapper<User> mapper = rs -> {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setEmail(rs.getString("email"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setActive(rs.getBoolean("active"));
        return u;
    };

    /** بيانات التحقق من هوية مستخدم: الملح والتجزئة وحالة القفل (لا تغادر طبقة الخدمات) */
    public static final class AuthRecord {
        public int id;
        public String salt;
        public String hash;
        public boolean active;
        public int failedAttempts;
        public LocalDateTime lockedUntil;
    }

    /**
     * @param username اسم الدخول
     * @return بيانات المصادقة أو null إن لم يوجد الحساب
     */
    public AuthRecord findAuth(String username) {
        return one("SELECT id,salt,password_hash,active,failed_attempts,locked_until FROM users WHERE username=?", rs -> {
            AuthRecord a = new AuthRecord();
            a.id = rs.getInt("id");
            a.salt = rs.getString("salt");
            a.hash = rs.getString("password_hash");
            a.active = rs.getBoolean("active");
            a.failedAttempts = rs.getInt("failed_attempts");
            a.lockedUntil = dateTime(rs, "locked_until");
            return a;
        }, username);
    }

    /**
     * @param id رقم المستخدم
     * @return المستخدم أو null
     */
    public User findById(int id) { return one("SELECT " + COLS + " FROM users WHERE id=?", mapper, id); }

    /**
     * @param username اسم الدخول
     * @return المستخدم أو null
     */
    public User findByUsername(String username) { return one("SELECT " + COLS + " FROM users WHERE username=?", mapper, username); }

    /** @return كل المستخدمين مرتبين بالدور ثم الاسم */
    public List<User> findAll() { return list("SELECT " + COLS + " FROM users ORDER BY role, full_name", mapper); }

    /** @return أسماء الدخول للحسابات النشطة (لقائمة شاشة الدخول) */
    public List<String> activeUsernames() {
        return list("SELECT username FROM users WHERE active=1 ORDER BY username", rs -> rs.getString(1));
    }

    /** @return المحامون فقط (المدير + المساعدون) لإسناد القضايا */
    public List<User> findStaff() {
        return list("SELECT " + COLS + " FROM users WHERE role IN ('MANAGING_ATTORNEY','ASSOCIATE') AND active=1 ORDER BY full_name", mapper);
    }

    /**
     * يسجل محاولة دخول فاشلة وقد يقفل الحساب.
     *
     * @param id          رقم المستخدم
     * @param failed      عدد المحاولات الفاشلة المتتالية بعد هذه المحاولة
     * @param lockedUntil وقت انتهاء القفل أو null
     */
    public void recordFailure(int id, int failed, LocalDateTime lockedUntil) {
        exec("UPDATE users SET failed_attempts=?, locked_until=? WHERE id=?", failed, lockedUntil, id);
    }

    /** @param id رقم المستخدم الذي نجح دخوله: يُصفَّر عداد الفشل ويُرفع القفل */
    public void clearFailures(int id) { exec("UPDATE users SET failed_attempts=0, locked_until=NULL WHERE id=?", id); }

    /**
     * يضبط كلمة مرور جديدة بملح جديد (ويصفّر عدّاد المحاولات الفاشلة).
     *
     * @param id    رقم المستخدم
     * @param plain كلمة المرور الصريحة
     */
    public void setPassword(int id, String plain) {
        String salt = PasswordUtil.newSalt();
        exec("UPDATE users SET salt=?, password_hash=?, failed_attempts=0, locked_until=NULL WHERE id=?",
                salt, PasswordUtil.hash(salt, plain), id);
    }

    /** @return عدد المستخدمين المسجلين (صفر = أول تشغيل ويلزم إنشاء حساب المدير) */
    public int count() {
        Integer n = one("SELECT COUNT(*) FROM users", rs -> rs.getInt(1));
        return n == null ? 0 : n;
    }

    /**
     * يرقّي تجزئة كلمة مرور قديمة إلى PBKDF2.
     *
     * @param id    رقم المستخدم
     * @param plain كلمة المرور الصريحة التي نجح بها الدخول للتو
     */
    public void upgradeHash(int id, String plain) {
        String salt = PasswordUtil.newSalt();
        exec("UPDATE users SET salt=?, password_hash=? WHERE id=?", salt, PasswordUtil.hash(salt, plain), id);
    }

    /**
     * يضيف مستخدماً جديداً.
     *
     * @param u        بيانات المستخدم
     * @param password كلمة المرور المؤقتة
     * @return رقم السجل
     */
    public int insert(User u, String password) {
        String salt = PasswordUtil.newSalt();
        return exec("INSERT INTO users(username,salt,password_hash,full_name,phone,email,role,active) VALUES(?,?,?,?,?,?,?,?)",
                u.getUsername(), salt, PasswordUtil.hash(salt, password), u.getFullName(), u.getPhone(), u.getEmail(),
                u.getRole(), u.isActive());
    }

    /**
     * يعدّل البيانات؛ وإن كانت newPassword غير فارغة تُعاد كلمة المرور . كله في معاملة واحدة.
     *
     * @param u           بيانات المستخدم
     * @param newPassword كلمة مرور جديدة أو فارغة للإبقاء
     */
    public void update(User u, String newPassword) {
        inTransaction(tx -> {
            tx.update("UPDATE users SET full_name=?,phone=?,email=?,role=?,active=?,failed_attempts=0,locked_until=NULL WHERE id=?",
                    u.getFullName(), u.getPhone(), u.getEmail(), u.getRole(), u.isActive(), u.getId());
            if (newPassword != null && !newPassword.isEmpty()) {
                String salt = PasswordUtil.newSalt();
                tx.update("UPDATE users SET salt=?,password_hash=? WHERE id=?", salt, PasswordUtil.hash(salt, newPassword), u.getId());
            }
            return null;
        });
    }
}
