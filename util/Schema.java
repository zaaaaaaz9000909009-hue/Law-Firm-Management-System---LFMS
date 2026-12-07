package lfms.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/**
 * إنشاء الجداول تلقائياً عند أول تشغيل (SQLite أو MySQL)، وإضافة حسابات الدخول الثلاثة فقط.
 * ثم ترقية قاعدة قديمة (إضافة جدول الصلاحيات وأعمدة المستندات الجديدة) دون فقد بياناتها.
 * (نص الجداول نفسه موجود للشرح في مجلد database)
 */
public final class Schema {
    private Schema() { }

    private static final String USERS_SQLITE = "CREATE TABLE users ( id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, salt TEXT NOT NULL, password_hash TEXT NOT NULL, full_name TEXT NOT NULL, phone TEXT, email TEXT, role TEXT NOT NULL CHECK (role IN ('MANAGING_ATTORNEY','ASSOCIATE','SECRETARY')), active INTEGER NOT NULL DEFAULT 1, failed_attempts INTEGER NOT NULL DEFAULT 0, locked_until TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP )";

    private static final String[] SQLITE = {
        USERS_SQLITE,
        "CREATE TABLE clients ( id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, client_type TEXT NOT NULL DEFAULT 'INDIVIDUAL' CHECK (client_type IN ('INDIVIDUAL','COMPANY')), category TEXT NOT NULL DEFAULT 'TEMPORARY' CHECK (category IN ('PERMANENT','TEMPORARY')), national_id TEXT, phone TEXT, email TEXT, address TEXT, notes TEXT, version INTEGER NOT NULL DEFAULT 0, created_at TEXT DEFAULT CURRENT_TIMESTAMP )",
        "CREATE INDEX idx_clients_name ON clients(full_name)",
        "CREATE INDEX idx_clients_phone ON clients(phone)",
        "CREATE TABLE cases ( id INTEGER PRIMARY KEY AUTOINCREMENT, case_number TEXT NOT NULL UNIQUE, title TEXT NOT NULL, case_type TEXT NOT NULL CHECK (case_type IN ('CIVIL','CRIMINAL','COMMERCIAL','SHARIA')), stage TEXT NOT NULL DEFAULT 'PRIMARY' CHECK (stage IN ('PRIMARY','APPEAL','CASSATION')), status TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','WON','LOST','SETTLED','CLOSED')), client_id INTEGER NOT NULL REFERENCES clients(id), lawyer_id INTEGER REFERENCES users(id) ON DELETE SET NULL, court_name TEXT, description TEXT, internal_notes TEXT, opened_date TEXT NOT NULL, fee_type TEXT NOT NULL DEFAULT 'FIXED' CHECK (fee_type IN ('FIXED','PERCENTAGE','HOURLY')), fee_value NUMERIC NOT NULL DEFAULT 0, claim_amount NUMERIC NOT NULL DEFAULT 0, version INTEGER NOT NULL DEFAULT 0, created_at TEXT DEFAULT CURRENT_TIMESTAMP )",
        "CREATE INDEX idx_cases_title ON cases(title)",
        "CREATE INDEX idx_cases_client ON cases(client_id)",
        "CREATE INDEX idx_cases_lawyer ON cases(lawyer_id)",
        "CREATE TABLE case_team ( case_id INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE, user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, PRIMARY KEY (case_id, user_id) )",
        "CREATE TABLE court_sessions ( id INTEGER PRIMARY KEY AUTOINCREMENT, case_id INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE, session_date TEXT NOT NULL, court_name TEXT, hall TEXT, circuit TEXT, judge_name TEXT, decision TEXT NOT NULL DEFAULT 'PENDING' CHECK (decision IN ('PENDING','ADJOURNED','WITNESSES','JUDGMENT')), decision_notes TEXT, appeal_deadline TEXT, version INTEGER NOT NULL DEFAULT 0 )",
        "CREATE INDEX idx_sessions_date ON court_sessions(session_date)",
        "CREATE INDEX idx_sessions_deadline ON court_sessions(appeal_deadline)",
        "CREATE TABLE documents ( id INTEGER PRIMARY KEY AUTOINCREMENT, case_id INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE, doc_group TEXT NOT NULL, version_no INTEGER NOT NULL DEFAULT 1, title TEXT NOT NULL, doc_type TEXT NOT NULL DEFAULT 'OTHER' CHECK (doc_type IN ('PLEADING','EVIDENCE','JUDGMENT','PETITION','CONTRACT','OTHER')), file_path TEXT NOT NULL DEFAULT '', original_name TEXT, size_bytes INTEGER NOT NULL DEFAULT 0, source TEXT NOT NULL DEFAULT 'FILE', content BLOB, uploaded_by TEXT, uploaded_at TEXT NOT NULL, change_note TEXT )",
        "CREATE INDEX idx_docs_group ON documents(doc_group, version_no)",
        "CREATE TABLE role_permissions ( role TEXT NOT NULL, permission TEXT NOT NULL, allowed INTEGER NOT NULL DEFAULT 0, PRIMARY KEY (role, permission) )",
        "CREATE TABLE invoices ( id INTEGER PRIMARY KEY AUTOINCREMENT, invoice_number TEXT NOT NULL UNIQUE, case_id INTEGER NOT NULL REFERENCES cases(id), client_id INTEGER NOT NULL REFERENCES clients(id), issue_date TEXT NOT NULL, fee_amount NUMERIC NOT NULL DEFAULT 0, expenses_amount NUMERIC NOT NULL DEFAULT 0, total NUMERIC NOT NULL DEFAULT 0, status TEXT NOT NULL DEFAULT 'UNPAID' CHECK (status IN ('UNPAID','PARTIAL','PAID')), notes TEXT )",
        "CREATE TABLE invoice_items ( id INTEGER PRIMARY KEY AUTOINCREMENT, invoice_id INTEGER NOT NULL REFERENCES invoices(id) ON DELETE CASCADE, description TEXT NOT NULL, is_expense INTEGER NOT NULL DEFAULT 0, amount NUMERIC NOT NULL )",
        "CREATE TABLE payments ( id INTEGER PRIMARY KEY AUTOINCREMENT, invoice_id INTEGER NOT NULL REFERENCES invoices(id) ON DELETE CASCADE, amount NUMERIC NOT NULL, pay_date TEXT NOT NULL, method TEXT, receipt_number TEXT NOT NULL UNIQUE, received_by TEXT )",
        "CREATE TABLE time_entries ( id INTEGER PRIMARY KEY AUTOINCREMENT, case_id INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE, user_id INTEGER NOT NULL REFERENCES users(id), work_date TEXT NOT NULL, hours NUMERIC NOT NULL, description TEXT, invoice_id INTEGER )",
        "CREATE TABLE audit_log ( id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, action TEXT NOT NULL, details TEXT, created_at TEXT NOT NULL )",
        "CREATE TABLE app_settings ( skey TEXT PRIMARY KEY, svalue TEXT NOT NULL )"
    };

    private static final String[] MYSQL = {
        "CREATE TABLE users ( id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, salt VARCHAR(64) NOT NULL, password_hash VARCHAR(255) NOT NULL, full_name VARCHAR(150) NOT NULL, phone VARCHAR(30), email VARCHAR(100), role VARCHAR(20) NOT NULL, active TINYINT(1) NOT NULL DEFAULT 1, failed_attempts INT NOT NULL DEFAULT 0, locked_until DATETIME NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE clients ( id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(150) NOT NULL, client_type VARCHAR(20) NOT NULL DEFAULT 'INDIVIDUAL', category VARCHAR(20) NOT NULL DEFAULT 'TEMPORARY', national_id VARCHAR(255), phone VARCHAR(30), email VARCHAR(100), address VARCHAR(255), notes VARCHAR(500), version INT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, INDEX idx_clients_name (full_name), INDEX idx_clients_phone (phone) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE cases ( id INT AUTO_INCREMENT PRIMARY KEY, case_number VARCHAR(30) NOT NULL UNIQUE, title VARCHAR(200) NOT NULL, case_type VARCHAR(20) NOT NULL, stage VARCHAR(20) NOT NULL DEFAULT 'PRIMARY', status VARCHAR(20) NOT NULL DEFAULT 'OPEN', client_id INT NOT NULL, lawyer_id INT NULL, court_name VARCHAR(150), description VARCHAR(1000), internal_notes TEXT, opened_date DATE NOT NULL, fee_type VARCHAR(20) NOT NULL DEFAULT 'FIXED', fee_value DECIMAL(12,2) NOT NULL DEFAULT 0, claim_amount DECIMAL(14,2) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_cases_client FOREIGN KEY (client_id) REFERENCES clients(id), CONSTRAINT fk_cases_lawyer FOREIGN KEY (lawyer_id) REFERENCES users(id) ON DELETE SET NULL, INDEX idx_cases_title (title), INDEX idx_cases_client (client_id), INDEX idx_cases_lawyer (lawyer_id) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE case_team ( case_id INT NOT NULL, user_id INT NOT NULL, PRIMARY KEY (case_id, user_id), CONSTRAINT fk_team_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE, CONSTRAINT fk_team_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE court_sessions ( id INT AUTO_INCREMENT PRIMARY KEY, case_id INT NOT NULL, session_date DATETIME NOT NULL, court_name VARCHAR(150), hall VARCHAR(50), circuit VARCHAR(100), judge_name VARCHAR(150), decision VARCHAR(20) NOT NULL DEFAULT 'PENDING', decision_notes VARCHAR(1000), appeal_deadline DATE NULL, version INT NOT NULL DEFAULT 0, CONSTRAINT fk_sessions_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE, INDEX idx_sessions_date (session_date), INDEX idx_sessions_deadline (appeal_deadline) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE documents ( id INT AUTO_INCREMENT PRIMARY KEY, case_id INT NOT NULL, doc_group VARCHAR(40) NOT NULL, version_no INT NOT NULL DEFAULT 1, title VARCHAR(200) NOT NULL, doc_type VARCHAR(20) NOT NULL DEFAULT 'OTHER', file_path VARCHAR(500) NOT NULL DEFAULT '', original_name VARCHAR(255), size_bytes BIGINT NOT NULL DEFAULT 0, source VARCHAR(20) NOT NULL DEFAULT 'FILE', content LONGBLOB, uploaded_by VARCHAR(150), uploaded_at DATETIME NOT NULL, change_note VARCHAR(500), CONSTRAINT fk_docs_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE, INDEX idx_docs_group (doc_group, version_no) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE role_permissions ( role VARCHAR(20) NOT NULL, permission VARCHAR(40) NOT NULL, allowed TINYINT(1) NOT NULL DEFAULT 0, PRIMARY KEY (role, permission) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE invoices ( id INT AUTO_INCREMENT PRIMARY KEY, invoice_number VARCHAR(30) NOT NULL UNIQUE, case_id INT NOT NULL, client_id INT NOT NULL, issue_date DATE NOT NULL, fee_amount DECIMAL(14,2) NOT NULL DEFAULT 0, expenses_amount DECIMAL(14,2) NOT NULL DEFAULT 0, total DECIMAL(14,2) NOT NULL DEFAULT 0, status VARCHAR(20) NOT NULL DEFAULT 'UNPAID', notes VARCHAR(500), CONSTRAINT fk_inv_case FOREIGN KEY (case_id) REFERENCES cases(id), CONSTRAINT fk_inv_client FOREIGN KEY (client_id) REFERENCES clients(id) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE invoice_items ( id INT AUTO_INCREMENT PRIMARY KEY, invoice_id INT NOT NULL, description VARCHAR(300) NOT NULL, is_expense TINYINT(1) NOT NULL DEFAULT 0, amount DECIMAL(14,2) NOT NULL, CONSTRAINT fk_items_inv FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE payments ( id INT AUTO_INCREMENT PRIMARY KEY, invoice_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, pay_date DATE NOT NULL, method VARCHAR(50), receipt_number VARCHAR(30) NOT NULL UNIQUE, received_by VARCHAR(150), CONSTRAINT fk_pay_inv FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE time_entries ( id INT AUTO_INCREMENT PRIMARY KEY, case_id INT NOT NULL, user_id INT NOT NULL, work_date DATE NOT NULL, hours DECIMAL(6,2) NOT NULL, description VARCHAR(300), invoice_id INT NULL, CONSTRAINT fk_time_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE, CONSTRAINT fk_time_user FOREIGN KEY (user_id) REFERENCES users(id) ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE audit_log ( id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NULL, action VARCHAR(100) NOT NULL, details VARCHAR(500), created_at DATETIME NOT NULL ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
        "CREATE TABLE app_settings ( skey VARCHAR(60) PRIMARY KEY, svalue VARCHAR(500) NOT NULL ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
    };

    /**
     * ينشئ الجداول إن لم تكن موجودة (بلا أي حساب افتراضي: المدير الأول يُنشأ عند أول تشغيل)، ثم يرقّي أي قاعدة أقدم.
     *
     * @param c     اتصال مفتوح
     * @param mysql true لقاعدة MySQL و false لـ SQLite
     * @throws SQLException عند فشل أي أمر
     */
    public static void createIfNeeded(Connection c, boolean mysql) throws SQLException {
        if (!tableExists(c, "users", mysql)) {
            boolean auto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    for (String s : (mysql ? MYSQL : SQLITE)) st.execute(s);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException ignored) { }
                throw e;
            } finally {
                c.setAutoCommit(auto);
            }
        }
        upgrade(c, mysql);
    }

    /** ترقية قاعدة أُنشئت بنسخة أقدم من البرنامج دون فقد بياناتها */
    private static void upgrade(Connection c, boolean mysql) throws SQLException {
        try (Statement st = c.createStatement()) {
            if (!tableExists(c, "role_permissions", mysql)) {
                st.execute(mysql
                    ? "CREATE TABLE role_permissions (role VARCHAR(20) NOT NULL, permission VARCHAR(40) NOT NULL, allowed TINYINT(1) NOT NULL DEFAULT 0, PRIMARY KEY (role, permission)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                    : "CREATE TABLE role_permissions (role TEXT NOT NULL, permission TEXT NOT NULL, allowed INTEGER NOT NULL DEFAULT 0, PRIMARY KEY (role, permission))");
            }
            if (!tableExists(c, "app_settings", mysql)) {
                st.execute(mysql
                    ? "CREATE TABLE app_settings ( skey VARCHAR(60) PRIMARY KEY, svalue VARCHAR(500) NOT NULL ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                    : "CREATE TABLE app_settings ( skey TEXT PRIMARY KEY, svalue TEXT NOT NULL )");
            }
            Set<String> cols = columns(c, "documents", mysql);
            if (!cols.contains("size_bytes")) st.execute("ALTER TABLE documents ADD COLUMN size_bytes " + (mysql ? "BIGINT" : "INTEGER") + " NOT NULL DEFAULT 0");
            if (!cols.contains("source"))     st.execute("ALTER TABLE documents ADD COLUMN source " + (mysql ? "VARCHAR(20)" : "TEXT") + " NOT NULL DEFAULT 'FILE'");
            if (!cols.contains("content"))    st.execute("ALTER TABLE documents ADD COLUMN content " + (mysql ? "LONGBLOB" : "BLOB"));

            // القفل المتفائل: عمود الإصدار
            for (String t : new String[]{"clients", "cases", "court_sessions"}) {
                if (!columns(c, t, mysql).contains("version"))
                    st.execute("ALTER TABLE " + t + " ADD COLUMN version " + (mysql ? "INT" : "INTEGER") + " NOT NULL DEFAULT 0");
            }
            upgradeUsers(c, st, mysql);
        }
    }

    /** أعمدة قفل الحساب (محاولات الدخول الفاشلة) وتوسيع حقول كلمة المرور لتتسع لتجزئة PBKDF2 */
    private static void upgradeUsers(Connection c, Statement st, boolean mysql) throws SQLException {
        Set<String> u = columns(c, "users", mysql);
        if (!u.contains("failed_attempts"))
            st.execute("ALTER TABLE users ADD COLUMN failed_attempts " + (mysql ? "INT" : "INTEGER") + " NOT NULL DEFAULT 0");
        if (!u.contains("locked_until"))
            st.execute("ALTER TABLE users ADD COLUMN locked_until " + (mysql ? "DATETIME NULL" : "TEXT"));
        if (mysql) {
            st.execute("ALTER TABLE users MODIFY password_hash VARCHAR(255) NOT NULL");
            st.execute("ALTER TABLE users MODIFY salt VARCHAR(64) NOT NULL");
        }
    }

    private static boolean tableExists(Connection c, String table, boolean mysql) throws SQLException {
        String sql = mysql
                ? "SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = '" + table + "'"
                : "SELECT 1 FROM sqlite_master WHERE type='table' AND name='" + table + "'";
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) { return rs.next(); }
    }

    private static Set<String> columns(Connection c, String table, boolean mysql) throws SQLException {
        Set<String> out = new HashSet<>();
        String sql = mysql
                ? "SELECT column_name FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = '" + table + "'"
                : "PRAGMA table_info(" + table + ")";
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) out.add((mysql ? rs.getString(1) : rs.getString("name")).toLowerCase());
        }
        return out;
    }
}
