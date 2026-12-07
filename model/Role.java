package lfms.model;

/**
 * أدوار المستخدمين (المدير / المحامي / السكرتير).
 * كل دالة can...() تسأل جدول الصلاحيات (Permissions) الذي يتحكم به المدير، فتتغير الواجهة بتغيير الصلاحيات.
 */
public enum Role {
    MANAGING_ATTORNEY("المدير (Managing Attorney)"),
    ASSOCIATE("المحامي (Associate)"),
    SECRETARY("السكرتير (Secretary)");

    private final String label;
    Role(String label) { this.label = label; }

    /**
     * يتحقق من إمكانية.
     *
     * @param p الكائن أو المعامل المطلوب
     * @return true إن تحقق الشرط
     */
    public boolean can(Permission p)           { return Permissions.has(this, p); }

    /**
     * يتحقق مما إذا كان admin.
     *
     * @return true إن تحقق الشرط
     */
    public boolean isAdmin()                   { return this == MANAGING_ATTORNEY; }
    /**
     * يتحقق مما إذا كان client.
     *
     * @return true إن تحقق الشرط
     */
    /**
     * يتحقق من إمكانية view clients.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canViewClients()            { return can(Permission.CLIENTS_VIEW); }
    /**
     * يتحقق من إمكانية register clients.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canRegisterClients()        { return can(Permission.CLIENTS_EDIT); }
    /**
     * يتحقق من إمكانية delete clients.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canDeleteClients()          { return can(Permission.CLIENTS_DELETE); }
    /**
     * يتحقق من إمكانية view all cases.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canViewAllCases()           { return can(Permission.CASES_VIEW_ALL); }
    /**
     * يتحقق من إمكانية create cases.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canCreateCases()            { return can(Permission.CASES_CREATE); }
    /**
     * يتحقق من إمكانية edit cases.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canEditCases()              { return can(Permission.CASES_EDIT); }
    /**
     * يتحقق من إمكانية progress cases.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canProgressCases()          { return can(Permission.CASES_PROGRESS); }
    /**
     * يتحقق من إمكانية assign lawyers.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canAssignLawyers()          { return can(Permission.CASES_ASSIGN); }
    /**
     * يتحقق من إمكانية delete cases.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canDeleteCases()            { return can(Permission.CASES_DELETE); }
    /**
     * يتحقق من إمكانية manage sessions.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canManageSessions()         { return can(Permission.SESSIONS_MANAGE); }
    /**
     * يتحقق من إمكانية update decisions.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canUpdateDecisions()        { return can(Permission.SESSIONS_DECIDE); }
    /**
     * يتحقق من إمكانية delete sessions.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canDeleteSessions()         { return can(Permission.SESSIONS_DELETE); }
    /**
     * يتحقق من إمكانية upload documents.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canUploadDocuments()        { return can(Permission.DOCUMENTS_UPLOAD); }
    /**
     * يتحقق من إمكانية log time.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canLogTime()                { return can(Permission.TIME_LOG); }
    /**
     * يتحقق من إمكانية view finance.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canViewFinance()            { return can(Permission.BILLING_VIEW); }
    /**
     * يتحقق من إمكانية issue invoices.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canIssueInvoices()          { return can(Permission.INVOICES_ISSUE); }
    /**
     * يتحقق من إمكانية record payments.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canRecordPayments()         { return can(Permission.PAYMENTS_RECORD); }
    /**
     * يتحقق من إمكانية view reports.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canViewReports()            { return can(Permission.REPORTS_VIEW); }
    /**
     * يتحقق من إمكانية manage users.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canManageUsers()            { return can(Permission.USERS_MANAGE); }
    /**
     * يتحقق من إمكانية manage permissions.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canManagePermissions()      { return can(Permission.PERMISSIONS_MANAGE); }
    /**
     * يتحقق من إمكانية backup.
     *
     * @return true إن تحقق الشرط
     */
    public boolean canBackup()                 { return can(Permission.BACKUP_MANAGE); }

    @Override public String toString() { return label; }
}
