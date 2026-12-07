package lfms.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * إعدادات البرنامج. تُقرأ من الملف config/lfms.properties (ويمكن تعديلها من شاشة "إعدادات الاتصال").
 * أهم إعداد: db.mode = sqlite (جهاز واحد) أو mysql (عدة أجهزة على شبكة محلية عبر IP الجهاز الرئيسي).
 */
public final class AppConfig {
    /**
     * مجلد بيانات البرنامج (الإعدادات + قاعدة SQLite + النسخ الاحتياطية). يُحدَّد بالترتيب:
     * 1) الخاصية -Dlfms.home  2) مجلد التشغيل الحالي إن كان فيه config أو data (وضع المشروع/النسخة المحمولة)
     * 3) المجلد LFMS داخل مجلد المستخدم (للتطبيق المثبّت على ويندوز أو ماك حيث لا يُسمح بالكتابة بجانب البرنامج).
     */
    private static final File HOME = detectHome();
    private static final File FILE = new File(HOME, "config/lfms.properties");
    private static final Properties P = new Properties();

    // ثوابت عامة
    public static final boolean MFA_ENABLED = false;     // التوثيق الثنائي (رمز تحقق عند الدخول)
    public static final int APPEAL_DAYS = 30;            // مدة الطعن بالأيام بعد صدور الحكم
    public static final int ALERT_SESSION_DAYS = 3;      // تنبيه قبل الجلسة بعدد أيام
    public static final int ALERT_APPEAL_DAYS = 7;       // تنبيه قبل آخر موعد للطعن بعدد أيام
    public static final int MAX_FILE_MB = 25;            // أقصى حجم للمستند المرفق
    /** المفتاح القديم المدمج: يُستعمل فقط لفك تشفير بيانات قديمة (البادئة ENC:). المفتاح الحالي عشوائي ومخزن في القاعدة (انظر CryptoUtil). */
    @Deprecated
    public static final String SECRET = "LFMS-2026-Secret-Key";

    static { load(); }

    private AppConfig() { }

    private static File detectHome() {
        String p = System.getProperty("lfms.home");
        if (p != null && !p.trim().isEmpty()) return new File(p.trim()).getAbsoluteFile();
        File cwd = new File(System.getProperty("user.dir")).getAbsoluteFile();
        if (new File(cwd, "config/lfms.properties").exists() || new File(cwd, "data").isDirectory()) return cwd;
        return new File(System.getProperty("user.home"), "LFMS");
    }

    /**
     * مجلد بيانات البرنامج الفعلي
     *
     * @return نتيجة العملية
     */
    public static File home() { return HOME; }

    /** المسار النسبي يُفسَّر بالنسبة لمجلد البرنامج، والمطلق يبقى كما هو */
    private static String resolve(String path) {
        File f = new File(path);
        return f.isAbsolute() ? f.getPath() : new File(HOME, path).getPath();
    }

    /**
     * يحمّل.
     */
    public static synchronized void load() {
        P.clear();
        P.setProperty("db.mode", "mysql");
        P.setProperty("sqlite.file", "data/lfms.db");
        P.setProperty("mysql.host", "127.0.0.1");
        P.setProperty("mysql.port", "3306");
        P.setProperty("mysql.database", "lfms_db");
        P.setProperty("mysql.user", "lfms");
        P.setProperty("mysql.password", "");
        P.setProperty("backup.dir", "backups");
        P.setProperty("backup.keep", "10");
        P.setProperty("mysqldump.path", "mysqldump");
        P.setProperty("mysql.path", "mysql");
        if (FILE.exists()) {
            try (Reader r = new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8)) {
                P.load(r);
            } catch (IOException ignored) { }
        }
    }

    /**
     * يحفظ.
     */
    public static synchronized void save() throws IOException {
        File dir = FILE.getAbsoluteFile().getParentFile();
        if (dir != null) dir.mkdirs();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            P.store(w, "LFMS settings  |  db.mode = sqlite (single device) or mysql (local network, set mysql.host to the main device IP)");
        }
    }

    /**
     * يعيد.
     *
     * @param key المفتاح أو الاسم
     * @return قيمة 
     */
    public static synchronized String get(String key) { return P.getProperty(key, ""); }
    /**
     * يضبط.
     *
     * @param key المفتاح أو الاسم
     * @param value القيمة
     */
    public static synchronized void set(String key, String value) { P.setProperty(key, value == null ? "" : value.trim()); }

    // ---------- قاعدة البيانات ----------
    /**
     * يتحقق مما إذا كان my sql.
     *
     * @return true إن تحقق الشرط
     */
    public static boolean isMySql() { return "mysql".equalsIgnoreCase(get("db.mode")); }
    /**
     * ينفّذ العملية: sqlite file.
     *
     * @return نتيجة العملية
     */
    public static String sqliteFile() { return resolve(get("sqlite.file")); }
    /**
     * ينفّذ العملية: db name.
     *
     * @return نتيجة العملية
     */
    public static String dbName() { return get("mysql.database"); }
    /**
     * ينفّذ العملية: db user.
     *
     * @return نتيجة العملية
     */
    public static String dbUser() { return get("mysql.user"); }
    /**
     * ينفّذ العملية: db pass.
     *
     * @return نتيجة العملية
     */
    public static String dbPass() { return get("mysql.password"); }
    /**
     * ينفّذ العملية: host.
     *
     * @return نتيجة العملية
     */
    public static String host() { return get("mysql.host"); }
    /**
     * ينفّذ العملية: port.
     *
     * @return نتيجة العملية
     */
    public static String port() { return get("mysql.port"); }

    /**
     * نص الاتصال (Connection String) حسب الوضع المختار
     *
     * @return نتيجة العملية
     */
    public static String dbUrl() { return isMySql() ? mysqlUrl(true) : "jdbc:sqlite:" + sqliteFile(); }

    /**
     * ينفّذ العملية: mysql url.
     *
     * @param withDb قيمة withDb
     * @return نتيجة العملية
     */
    public static String mysqlUrl(boolean withDb) {
        return "jdbc:mysql://" + host() + ":" + port() + "/" + (withDb ? dbName() : "")
                + "?useUnicode=true&characterEncoding=UTF-8&" + (mysqlSsl() ? "useSSL=true&requireSSL=false&verifyServerCertificate=false" : "useSSL=false")
                + "&allowPublicKeyRetrieval=true&connectTimeout=5000";
    }

    /**
     * ينفّذ العملية: connection label.
     *
     * @return نتيجة العملية
     */
    public static String connectionLabel() {
        return isMySql() ? "شبكة محلية - الخادم " + host() + ":" + port() : "جهاز واحد (SQLite)";
    }

    // ---------- النسخ الاحتياطي ----------
    /**
     * ينشئ نسخة احتياطية من dir.
     *
     * @return نتيجة العملية
     */
    public static String backupDir() { return resolve(get("backup.dir")); }
    /**
     * ينشئ نسخة احتياطية من keep.
     *
     * @return نتيجة العملية
     */
    public static int backupKeep() { try { return Integer.parseInt(get("backup.keep")); } catch (NumberFormatException e) { return 10; } }
    /**
     * النسخ التلقائي اليومي: مفعّل افتراضياً في وضع الجهاز الواحد فقط (في الشبكة يتم على الجهاز الرئيسي)
     *
     * @return نتيجة العملية
     */
    public static boolean autoBackup() {
        String v = get("backup.auto");
        return v.isEmpty() ? !isMySql() : Boolean.parseBoolean(v);
    }

    // ---------- شاشة الدخول: أسماء المستخدمين ----------
    /**
     * هل تُعرض أسماء المستخدمين النشطين من القاعدة في قائمة الدخول؟ (login.listUsers=false لإيقافه)
     *
     * @return نتيجة العملية
     */
    public static boolean listUsers() {
        String v = get("login.listUsers");
        return v.isEmpty() || Boolean.parseBoolean(v);
    }

    /**
     * آخر أسماء مستخدمين سجّلوا الدخول من هذا الجهاز (الأحدث أولاً)
     *
     * @return نتيجة العملية
     */
    public static java.util.List<String> recentUsers() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String n : get("login.recent").split(",")) if (!n.trim().isEmpty()) out.add(n.trim());
        return out;
    }

    /**
     * يتذكر اسم المستخدم بعد دخول ناجح ويحفظه في ملف الإعدادات
     *
     * @param username اسم المستخدم
     */
    public static void rememberUser(String username) {
        java.util.List<String> l = recentUsers();
        l.remove(username);
        l.add(0, username);
        while (l.size() > 5) l.remove(l.size() - 1);
        set("login.recent", String.join(",", l));
        try { save(); } catch (IOException ignored) { /* عدم حفظ التذكير لا يمنع الدخول */ }
    }

    /**
     * هل يُشفَّر الاتصال بخادم MySQL (SSL)؟ يُفعَّل بالإعداد mysql.ssl=true (الافتراضي false حتى لا يتعطل اتصال خادم لا يدعمه)
     *
     * @return نتيجة العملية
     */
    public static boolean mysqlSsl() { return Boolean.parseBoolean(get("mysql.ssl")); }

    /**
     * يحدد مسار أداة MySQL (mysqldump أو mysql): القيمة المكتوبة في الإعدادات إن كانت مساراً كاملاً موجوداً،
     * وإلا يبحث في أماكن التثبيت المعتادة على ويندوز وماك ولينكس، وإلا يبقى الاسم المجرد (يُبحث عنه في PATH).
     *
     * @param configKey mysqldump.path أو mysql.path
     * @param exe       اسم الأداة بدون امتداد
     * @return مسار الأداة أو اسمها
     */
    public static String mysqlTool(String configKey, String exe) {
        String configured = get(configKey);
        if (configured.contains("/") || configured.contains("\\")) {
            if (new File(configured).isFile()) return configured;
        }
        boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        String file = win ? exe + ".exe" : exe;
        java.util.List<File> dirs = new java.util.ArrayList<>();
        if (win) {
            for (String base : new String[]{"C:\\Program Files\\MySQL", "C:\\Program Files (x86)\\MySQL", "C:\\Program Files\\MariaDB"}) {
                File[] subs = new File(base).listFiles();
                if (subs != null) for (File d : subs) dirs.add(new File(d, "bin"));
            }
            dirs.add(new File("C:\\xampp\\mysql\\bin"));
        } else {
            for (String d : new String[]{"/usr/local/mysql/bin", "/opt/homebrew/bin", "/opt/homebrew/opt/mysql/bin", "/usr/local/bin", "/usr/bin"})
                dirs.add(new File(d));
        }
        for (File d : dirs) {
            File f = new File(d, file);
            if (f.isFile()) return f.getPath();
        }
        return configured.isEmpty() ? exe : configured;
    }
}
