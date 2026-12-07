-- =====================================================================
--  LFMS - مخطط قاعدة بيانات SQLite (قاعدة فارغة) - وضع الجهاز الواحد
--  الملف الفعلي للبيانات:  data/lfms.db  (داخل مجلد المشروع)
--  هذا الملف للتوثيق والشرح؛ البرنامج ينشئ نفس الجداول تلقائياً إن لم يجد القاعدة.
-- =====================================================================

-- المستخدمون: المدير / المحامي / السكرتير
CREATE TABLE users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    salt          TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    full_name     TEXT NOT NULL,
    phone         TEXT,
    email         TEXT,
    role          TEXT NOT NULL CHECK (role IN ('MANAGING_ATTORNEY','ASSOCIATE','SECRETARY')),
    active        INTEGER NOT NULL DEFAULT 1,
    created_at    TEXT DEFAULT CURRENT_TIMESTAMP
);

-- الموكلون
CREATE TABLE clients (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name   TEXT NOT NULL,
    client_type TEXT NOT NULL DEFAULT 'INDIVIDUAL' CHECK (client_type IN ('INDIVIDUAL','COMPANY')),
    category    TEXT NOT NULL DEFAULT 'TEMPORARY'  CHECK (category IN ('PERMANENT','TEMPORARY')),
    national_id TEXT,
    phone       TEXT,
    email       TEXT,
    address     TEXT,
    notes       TEXT,
    created_at  TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_clients_name  ON clients(full_name);
CREATE INDEX idx_clients_phone ON clients(phone);

-- القضايا
CREATE TABLE cases (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    case_number    TEXT NOT NULL UNIQUE,
    title          TEXT NOT NULL,
    case_type      TEXT NOT NULL CHECK (case_type IN ('CIVIL','CRIMINAL','COMMERCIAL','SHARIA')),
    stage          TEXT NOT NULL DEFAULT 'PRIMARY' CHECK (stage IN ('PRIMARY','APPEAL','CASSATION')),
    status         TEXT NOT NULL DEFAULT 'OPEN'    CHECK (status IN ('OPEN','WON','LOST','SETTLED','CLOSED')),
    client_id      INTEGER NOT NULL REFERENCES clients(id),
    lawyer_id      INTEGER REFERENCES users(id) ON DELETE SET NULL,
    court_name     TEXT,
    description    TEXT,
    internal_notes TEXT,
    opened_date    TEXT NOT NULL,
    fee_type       TEXT NOT NULL DEFAULT 'FIXED' CHECK (fee_type IN ('FIXED','PERCENTAGE','HOURLY')),
    fee_value      NUMERIC NOT NULL DEFAULT 0,
    claim_amount   NUMERIC NOT NULL DEFAULT 0,
    created_at     TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_cases_title  ON cases(title);
CREATE INDEX idx_cases_client ON cases(client_id);
CREATE INDEX idx_cases_lawyer ON cases(lawyer_id);

-- الفريق القانوني للقضية
CREATE TABLE case_team (
    case_id INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (case_id, user_id)
);

-- الجلسات
CREATE TABLE court_sessions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    case_id         INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    session_date    TEXT NOT NULL,
    court_name      TEXT,
    hall            TEXT,
    circuit         TEXT,
    judge_name      TEXT,
    decision        TEXT NOT NULL DEFAULT 'PENDING' CHECK (decision IN ('PENDING','ADJOURNED','WITNESSES','JUDGMENT')),
    decision_notes  TEXT,
    appeal_deadline TEXT
);
CREATE INDEX idx_sessions_date     ON court_sessions(session_date);
CREATE INDEX idx_sessions_deadline ON court_sessions(appeal_deadline);

-- المستندات: محتوى الملف نفسه يُخزَّن في العمود content (فتتوفر لكل الأجهزة وتدخل في النسخ الاحتياطي)
-- كل إصدار = سجل جديد بنفس doc_group
CREATE TABLE documents (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    case_id       INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    doc_group     TEXT NOT NULL,
    version_no    INTEGER NOT NULL DEFAULT 1,
    title         TEXT NOT NULL,
    doc_type      TEXT NOT NULL DEFAULT 'OTHER' CHECK (doc_type IN ('PLEADING','EVIDENCE','JUDGMENT','PETITION','CONTRACT','OTHER')),
    file_path     TEXT NOT NULL DEFAULT '',
    original_name TEXT,
    size_bytes    INTEGER NOT NULL DEFAULT 0,
    source        TEXT NOT NULL DEFAULT 'FILE',
    content       BLOB,
    uploaded_by   TEXT,
    uploaded_at   TEXT NOT NULL,
    change_note   TEXT
);
CREATE INDEX idx_docs_group ON documents(doc_group, version_no);

-- الصلاحيات التي يعدّلها المدير (الافتراضي في الكود، والجدول يحفظ التعديلات فقط)
CREATE TABLE role_permissions (
    role       TEXT NOT NULL,
    permission TEXT NOT NULL,
    allowed    INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (role, permission)
);

-- الفواتير
CREATE TABLE invoices (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_number  TEXT NOT NULL UNIQUE,
    case_id         INTEGER NOT NULL REFERENCES cases(id),
    client_id       INTEGER NOT NULL REFERENCES clients(id),
    issue_date      TEXT NOT NULL,
    fee_amount      NUMERIC NOT NULL DEFAULT 0,
    expenses_amount NUMERIC NOT NULL DEFAULT 0,
    total           NUMERIC NOT NULL DEFAULT 0,
    status          TEXT NOT NULL DEFAULT 'UNPAID' CHECK (status IN ('UNPAID','PARTIAL','PAID')),
    notes           TEXT
);

CREATE TABLE invoice_items (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id  INTEGER NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    description TEXT NOT NULL,
    is_expense  INTEGER NOT NULL DEFAULT 0,
    amount      NUMERIC NOT NULL
);

CREATE TABLE payments (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id     INTEGER NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    amount         NUMERIC NOT NULL,
    pay_date       TEXT NOT NULL,
    method         TEXT,
    receipt_number TEXT NOT NULL UNIQUE,
    received_by    TEXT
);

-- ساعات العمل (للأتعاب بالساعات). invoice_id فارغ = لم تُفوتر بعد
CREATE TABLE time_entries (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    case_id     INTEGER NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    user_id     INTEGER NOT NULL REFERENCES users(id),
    work_date   TEXT NOT NULL,
    hours       NUMERIC NOT NULL,
    description TEXT,
    invoice_id  INTEGER
);

-- سجل العمليات
CREATE TABLE audit_log (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id    INTEGER,
    action     TEXT NOT NULL,
    details    TEXT,
    created_at TEXT NOT NULL
);
