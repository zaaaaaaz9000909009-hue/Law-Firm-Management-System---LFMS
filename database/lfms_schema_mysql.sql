-- =====================================================================
--  LFMS - مخطط قاعدة بيانات MySQL / MariaDB - وضع الشبكة المحلية
--  البرنامج ينشئ هذه الجداول تلقائياً عند أول اتصال بالخادم؛ هذا الملف للتوثيق أو للتنفيذ اليدوي.
--  أنشئ القاعدة أولاً:  CREATE DATABASE lfms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- =====================================================================

CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    salt          VARCHAR(32) NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    phone         VARCHAR(30),
    email         VARCHAR(100),
    role          VARCHAR(20) NOT NULL,
    active        TINYINT(1) NOT NULL DEFAULT 1,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE clients (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(150) NOT NULL,
    client_type VARCHAR(20) NOT NULL DEFAULT 'INDIVIDUAL',
    category    VARCHAR(20) NOT NULL DEFAULT 'TEMPORARY',
    national_id VARCHAR(255),
    phone       VARCHAR(30),
    email       VARCHAR(100),
    address     VARCHAR(255),
    notes       VARCHAR(500),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_clients_name (full_name),
    INDEX idx_clients_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cases (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    case_number    VARCHAR(30) NOT NULL UNIQUE,
    title          VARCHAR(200) NOT NULL,
    case_type      VARCHAR(20) NOT NULL,
    stage          VARCHAR(20) NOT NULL DEFAULT 'PRIMARY',
    status         VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    client_id      INT NOT NULL,
    lawyer_id      INT NULL,
    court_name     VARCHAR(150),
    description    VARCHAR(1000),
    internal_notes TEXT,
    opened_date    DATE NOT NULL,
    fee_type       VARCHAR(20) NOT NULL DEFAULT 'FIXED',
    fee_value      DECIMAL(12,2) NOT NULL DEFAULT 0,
    claim_amount   DECIMAL(14,2) NOT NULL DEFAULT 0,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cases_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_cases_lawyer FOREIGN KEY (lawyer_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_cases_title (title),
    INDEX idx_cases_client (client_id),
    INDEX idx_cases_lawyer (lawyer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE case_team (
    case_id INT NOT NULL,
    user_id INT NOT NULL,
    PRIMARY KEY (case_id, user_id),
    CONSTRAINT fk_team_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE,
    CONSTRAINT fk_team_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE court_sessions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    case_id         INT NOT NULL,
    session_date    DATETIME NOT NULL,
    court_name      VARCHAR(150),
    hall            VARCHAR(50),
    circuit         VARCHAR(100),
    judge_name      VARCHAR(150),
    decision        VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    decision_notes  VARCHAR(1000),
    appeal_deadline DATE NULL,
    CONSTRAINT fk_sessions_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE,
    INDEX idx_sessions_date (session_date),
    INDEX idx_sessions_deadline (appeal_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE documents (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    case_id       INT NOT NULL,
    doc_group     VARCHAR(40) NOT NULL,
    version_no    INT NOT NULL DEFAULT 1,
    title         VARCHAR(200) NOT NULL,
    doc_type      VARCHAR(20) NOT NULL DEFAULT 'OTHER',
    file_path     VARCHAR(500) NOT NULL DEFAULT '',
    original_name VARCHAR(255),
    size_bytes    BIGINT NOT NULL DEFAULT 0,
    source        VARCHAR(20) NOT NULL DEFAULT 'FILE',
    content       LONGBLOB,
    uploaded_by   VARCHAR(150),
    uploaded_at   DATETIME NOT NULL,
    change_note   VARCHAR(500),
    CONSTRAINT fk_docs_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE,
    INDEX idx_docs_group (doc_group, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE role_permissions (
    role       VARCHAR(20) NOT NULL,
    permission VARCHAR(40) NOT NULL,
    allowed    TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (role, permission)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE invoices (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number  VARCHAR(30) NOT NULL UNIQUE,
    case_id         INT NOT NULL,
    client_id       INT NOT NULL,
    issue_date      DATE NOT NULL,
    fee_amount      DECIMAL(14,2) NOT NULL DEFAULT 0,
    expenses_amount DECIMAL(14,2) NOT NULL DEFAULT 0,
    total           DECIMAL(14,2) NOT NULL DEFAULT 0,
    status          VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    notes           VARCHAR(500),
    CONSTRAINT fk_inv_case FOREIGN KEY (case_id) REFERENCES cases(id),
    CONSTRAINT fk_inv_client FOREIGN KEY (client_id) REFERENCES clients(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE invoice_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id  INT NOT NULL,
    description VARCHAR(300) NOT NULL,
    is_expense  TINYINT(1) NOT NULL DEFAULT 0,
    amount      DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_items_inv FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payments (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id     INT NOT NULL,
    amount         DECIMAL(14,2) NOT NULL,
    pay_date       DATE NOT NULL,
    method         VARCHAR(50),
    receipt_number VARCHAR(30) NOT NULL UNIQUE,
    received_by    VARCHAR(150),
    CONSTRAINT fk_pay_inv FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE time_entries (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    case_id     INT NOT NULL,
    user_id     INT NOT NULL,
    work_date   DATE NOT NULL,
    hours       DECIMAL(6,2) NOT NULL,
    description VARCHAR(300),
    invoice_id  INT NULL,
    CONSTRAINT fk_time_case FOREIGN KEY (case_id) REFERENCES cases(id) ON DELETE CASCADE,
    CONSTRAINT fk_time_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE audit_log (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NULL,
    action     VARCHAR(100) NOT NULL,
    details    VARCHAR(500),
    created_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
