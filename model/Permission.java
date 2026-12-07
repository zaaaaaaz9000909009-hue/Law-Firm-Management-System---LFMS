package lfms.model;

/** كل صلاحية في النظام. المدير يملكها جميعاً دائماً، ويتحكم بصلاحيات المحامي والسكرتير من شاشة "الصلاحيات". */
public enum Permission {
    CLIENTS_VIEW("الموكلون", "عرض الموكلين"),
    CLIENTS_EDIT("الموكلون", "إضافة وتعديل الموكلين"),
    CLIENTS_DELETE("الموكلون", "حذف الموكلين"),

    CASES_VIEW_ALL("القضايا", "رؤية كل القضايا (بدونها يرى قضاياه فقط)"),
    CASES_CREATE("القضايا", "فتح قضية جديدة"),
    CASES_EDIT("القضايا", "تعديل بيانات القضية والأتعاب"),
    CASES_PROGRESS("القضايا", "تعديل درجة التقاضي والحالة والملاحظات الداخلية"),
    CASES_ASSIGN("القضايا", "تعيين المحامي والفريق القانوني"),
    CASES_DELETE("القضايا", "حذف القضايا"),

    SESSIONS_MANAGE("الجلسات", "إضافة وتعديل مواعيد الجلسات"),
    SESSIONS_DECIDE("الجلسات", "تسجيل قرارات الجلسات"),
    SESSIONS_DELETE("الجلسات", "حذف الجلسات"),

    DOCUMENTS_UPLOAD("المستندات", "إرفاق المستندات (من الكمبيوتر أو السكانر)"),
    TIME_LOG("الأتعاب", "تسجيل ساعات العمل"),

    BILLING_VIEW("الفواتير", "عرض الفواتير والدفعات"),
    INVOICES_ISSUE("الفواتير", "إصدار الفواتير"),
    PAYMENTS_RECORD("الفواتير", "تسجيل الدفعات"),

    REPORTS_VIEW("الإدارة", "عرض التقارير"),
    USERS_MANAGE("الإدارة", "إدارة المستخدمين"),
    PERMISSIONS_MANAGE("الإدارة", "التحكم بالصلاحيات"),
    BACKUP_MANAGE("الإدارة", "النسخ الاحتياطي والاستعادة");

    private final String group, label;

    Permission(String group, String label) { this.group = group; this.label = label; }

    /**
     * يعيد group.
     *
     * @return قيمة group
     */
    public String getGroup() { return group; }
    /**
     * يعيد label.
     *
     * @return قيمة label
     */
    public String getLabel() { return label; }
}
