package lfms.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * الاتصال بقاعدة البيانات عبر JDBC بوضعين:
 *  - SQLite: ملف محلي data/lfms.db (جهاز واحد، بلا خادم).
 *  - MySQL : خادم على الجهاز الرئيسي يُتصل به عبر عنوان IP (عدة أجهزة على شبكة محلية).
 * تُنشأ الجداول تلقائياً عند أول اتصال (انظر Schema).
 */
public final class DB {
    private static boolean ready = false;

    private DB() { }

    /**
     * يعيد.
     *
     * @return قيمة 
     */
    public static synchronized Connection get() throws SQLException {
        boolean my = AppConfig.isMySql();
        loadDriver(my);
        Connection c;
        if (my) {
            if (!ready) ensureMySqlDatabase();
            c = DriverManager.getConnection(AppConfig.dbUrl(), AppConfig.dbUser(), AppConfig.dbPass());
        } else {
            if (!ready) {
                File dir = new File(AppConfig.sqliteFile()).getAbsoluteFile().getParentFile();
                if (dir != null) dir.mkdirs();
            }
            c = DriverManager.getConnection(AppConfig.dbUrl());
            try (Statement st = c.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");     // SQLite لا يفعّل المفاتيح الأجنبية تلقائياً
                st.execute("PRAGMA busy_timeout = 5000");
            }
        }
        if (!ready) {
            Schema.createIfNeeded(c, my);
            ready = true;
            try { CryptoUtil.warmUp(); } catch (RuntimeException ignored) { /* يُعاد المحاولة عند أول استعمال */ }
        }
        return c;
    }

    private static void loadDriver(boolean my) throws SQLException {
        if (!my) {
            try { Class.forName("org.sqlite.JDBC"); return; }
            catch (ClassNotFoundException e) {
                throw new SQLException("مكتبة SQLite JDBC غير موجودة. ضع ملف sqlite-jdbc-3.36.0.3.jar في مجلد lib وأضفه من Properties > Libraries.");
            }
        }
        for (String cls : new String[]{"com.mysql.cj.jdbc.Driver", "com.mysql.jdbc.Driver"}) {
            try { Class.forName(cls); return; } catch (ClassNotFoundException ignored) { }
        }
        throw new SQLException("مكتبة MySQL Connector غير موجودة. ضع ملف mysql-connector-java-5.1.49.jar في مجلد lib وأضفه من Properties > Libraries.");
    }

    /** ينشئ قاعدة MySQL إن لم تكن موجودة (إن لم تكن الصلاحية متاحة نتجاهل ونتابع بالاتصال العادي) */
    private static void ensureMySqlDatabase() {
        try (Connection c = DriverManager.getConnection(AppConfig.mysqlUrl(false), AppConfig.dbUser(), AppConfig.dbPass());
             Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + AppConfig.dbName() + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ignored) { }
    }

    /** يُستدعى بعد تغيير إعدادات الاتصال ليُعاد فحص الجداول */
    public static synchronized void reset() { ready = false; }

    /**
     * يتحقق مما إذا كان my sql.
     *
     * @return true إن تحقق الشرط
     */
    public static boolean isMySql() { return AppConfig.isMySql(); }

    /**
     * استعلام رقم آخر سجل أُضيف على الاتصال نفسه
     *
     * @return نتيجة العملية
     */
    public static String lastIdSql() { return isMySql() ? "SELECT LAST_INSERT_ID()" : "SELECT last_insert_rowid()"; }

    /**
     * يرجع null إذا نجح الاتصال، أو نص الخطأ
     *
     * @return نتيجة العملية
     */
    public static String testConnection() {
        try (Connection c = get()) { return null; } catch (SQLException e) { return e.getMessage(); }
    }

    /**
     * ينفّذ العملية: file path.
     *
     * @return نتيجة العملية
     */
    public static String filePath() { return new File(AppConfig.sqliteFile()).getAbsolutePath(); }
}
