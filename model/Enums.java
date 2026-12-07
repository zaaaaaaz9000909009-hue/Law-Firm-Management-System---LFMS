package lfms.model;

/** تجميع كل القوائم (Enums) المستخدمة في النظام. كل قيمة لها اسم عربي يظهر في الواجهة. */
public final class Enums {
    private Enums() { }

    public enum CaseType {
        CIVIL("مدني"), CRIMINAL("جنائي"), COMMERCIAL("تجاري"), SHARIA("شرعي");
        private final String label;
        CaseType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Stage {
        PRIMARY("ابتدائي"), APPEAL("استئناف"), CASSATION("عليا / نقض");
        private final String label;
        Stage(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum CaseStatus {
        OPEN("جارية"), WON("مكسوبة"), LOST("خاسرة"), SETTLED("تسوية"), CLOSED("مغلقة");
        private final String label;
        CaseStatus(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum ClientType {
        INDIVIDUAL("فرد"), COMPANY("شركة");
        private final String label;
        ClientType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum ClientCategory {
        PERMANENT("دائم"), TEMPORARY("مؤقت");
        private final String label;
        ClientCategory(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum FeeType {
        FIXED("أتعاب مقطوعة"), PERCENTAGE("نسبة مئوية"), HOURLY("بالساعات");
        private final String label;
        FeeType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Decision {
        PENDING("قيد الانتظار"), ADJOURNED("تأجيل"), WITNESSES("استدعاء شهود"), JUDGMENT("صدور حكم");
        private final String label;
        Decision(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum DocType {
        PLEADING("مذكرة"), EVIDENCE("دليل"), JUDGMENT("حكم"), PETITION("صحيفة دعوى"), CONTRACT("عقد"), OTHER("أخرى");
        private final String label;
        DocType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum InvoiceStatus {
        UNPAID("غير مسددة"), PARTIAL("مسددة جزئياً"), PAID("مسددة");
        private final String label;
        InvoiceStatus(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

}
