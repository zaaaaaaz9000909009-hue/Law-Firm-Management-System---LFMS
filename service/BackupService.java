package lfms.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lfms.dao.AuditDao;
import lfms.model.Permission;
import lfms.util.AppConfig;
import lfms.util.DB;

/**
 * النسخ الاحتياطي والاستعادة.
 *  - SQLite: نسخة متسقة من ملف القاعدة بأمر VACUUM INTO (آمنة حتى والبرنامج يعمل)، والاستعادة بنسخ الملف.
 *  - MySQL : عبر أداتي mysqldump و mysql (مسارهما في config/lfms.properties).
 * المستندات المرفقة مخزنة داخل القاعدة، فتدخل تلقائياً في النسخة الاحتياطية.
 */
public class BackupService {
    private static final String PREFIX = "lfms_backup_";

    /**
     * ينفّذ العملية: dir.
     *
     * @return نتيجة العملية
     */
    public static File dir() {
        File d = new File(AppConfig.backupDir()).getAbsoluteFile();
        d.mkdirs();
        return d;
    }

    /**
     * النسخ الموجودة، الأحدث أولاً
     *
     * @return نتيجة العملية
     */
    public static List<File> list() {
        File[] fs = dir().listFiles((d, n) -> n.startsWith(PREFIX) && (n.endsWith(".db") || n.endsWith(".sql")));
        List<File> out = fs == null ? new ArrayList<File>() : new ArrayList<>(Arrays.asList(fs));
        Collections.sort(out, new Comparator<File>() {
            @Override public int compare(File a, File b) { return Long.compare(b.lastModified(), a.lastModified()); }
        });
        return out;
    }

    /**
     * ينشئ نسخة احتياطية الآن (يتطلب صلاحية النسخ الاحتياطي).
     *
     * @return ملف النسخة
     * @throws IOException  عند فشل أداة النسخ
     * @throws SQLException عند فشل الاتصال بالقاعدة
     */
    public File backupNow() throws IOException, SQLException {
        Guard.require(Permission.BACKUP_MANAGE);
        return doBackup();
    }

    private File doBackup() throws IOException, SQLException {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File out;
        if (!AppConfig.isMySql()) {
            out = new File(dir(), PREFIX + stamp + ".db");
            try (Connection c = DB.get(); Statement st = c.createStatement()) {
                st.execute("VACUUM INTO '" + out.getAbsolutePath().replace("'", "''") + "'");
            }
        } else {
            out = new File(dir(), PREFIX + stamp + ".sql");
            run(new String[]{AppConfig.mysqlTool("mysqldump.path", "mysqldump"), "--host=" + AppConfig.host(), "--port=" + AppConfig.port(),
                    "--user=" + AppConfig.dbUser(), "--default-character-set=utf8mb4", "--single-transaction", "--hex-blob",
                    "--result-file=" + out.getAbsolutePath(), AppConfig.dbName()}, null, "mysqldump.path");
        }
        prune();
        AuditDao.log("نسخ احتياطي", out.getName());
        return out;
    }

    /**
     * يستعيد القاعدة من ملف نسخة. تؤخذ نسخة أمان من الوضع الحالي أولاً.
     *
     * @param backup قيمة backup
     */
    public void restore(File backup) throws IOException, SQLException {
        Guard.require(Permission.BACKUP_MANAGE);
        if (!backup.isFile()) throw new IOException("ملف النسخة غير موجود");
        File safety = doBackup();   // نسخة أمان قبل الاستعادة
        if (!AppConfig.isMySql()) {
            if (!isSqlite(backup)) throw new IOException("الملف ليس قاعدة SQLite صالحة");
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + backup.getAbsolutePath());
                 Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
                rs.next();
            } catch (SQLException e) { throw new IOException("الملف ليس نسخة صالحة من قاعدة المنظومة"); }
            Files.copy(backup.toPath(), new File(AppConfig.sqliteFile()).toPath(), StandardCopyOption.REPLACE_EXISTING);
        } else {
            if (!backup.getName().endsWith(".sql")) throw new IOException("في وضع الشبكة اختر ملف نسخة بامتداد .sql");
            run(new String[]{AppConfig.mysqlTool("mysql.path", "mysql"), "--host=" + AppConfig.host(), "--port=" + AppConfig.port(),
                    "--user=" + AppConfig.dbUser(), "--default-character-set=utf8mb4", AppConfig.dbName()}, backup, "mysql.path");
        }
        DB.reset();
        AuditDao.log("استعادة نسخة احتياطية", backup.getName() + " (نسخة الأمان: " + safety.getName() + ")");
    }

    /** نسخة تلقائية مرة واحدة يومياً (تُستدعى عند تشغيل البرنامج) */
    public static void autoBackupIfDue() {
        try {
            if (!AppConfig.autoBackup()) return;
            String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
            for (File f : list()) if (f.getName().startsWith(PREFIX + today)) return;
            new BackupService().doBackup();
        } catch (Exception ignored) { /* النسخ التلقائي لا يجب أن يوقف البرنامج */ }
    }

    private static void prune() {
        List<File> all = list();
        for (int i = AppConfig.backupKeep(); i < all.size(); i++) all.get(i).delete();
    }

    private static boolean isSqlite(File f) throws IOException {
        byte[] h = new byte[15];
        try (InputStream in = new FileInputStream(f)) { if (in.read(h) < 15) return false; }
        return "SQLite format 3".equals(new String(h, "US-ASCII"));
    }

    /** تشغيل أداة خارجية (mysqldump / mysql) مع كلمة المرور عبر متغير بيئة بدل سطر الأوامر */
    private static void run(String[] cmd, File stdin, String configKey) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.environment().put("MYSQL_PWD", AppConfig.dbPass());
        pb.redirectErrorStream(true);
        if (stdin != null) pb.redirectInput(stdin);
        Process p;
        try {
            p = pb.start();
        } catch (IOException e) {
            throw new IOException("تعذر تشغيل الأداة. حدّد مسارها الكامل في config/lfms.properties (" + configKey
                    + ")، مثال: C:\\xampp\\mysql\\bin\\" + (configKey.startsWith("mysqldump") ? "mysqldump.exe" : "mysql.exe"));
        }
        StringBuilder out = new StringBuilder();
        try (InputStream in = p.getInputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.append(new String(buf, 0, n, "UTF-8"));
        }
        try {
            if (!p.waitFor(10, TimeUnit.MINUTES)) { p.destroyForcibly(); throw new IOException("انتهت مهلة العملية"); }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (p.exitValue() != 0) throw new IOException("فشلت العملية: " + out.toString().trim());
    }
}
