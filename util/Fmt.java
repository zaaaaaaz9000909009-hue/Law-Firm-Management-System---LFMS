package lfms.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** تنسيق التواريخ والمبالغ للعرض. */
public final class Fmt {
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private Fmt() { }
    /**
     * ينفّذ العملية: d.
     *
     * @param x الإحداثي الأفقي
     * @return نتيجة العملية
     */
    public static String d(LocalDate x) { return x == null ? "" : x.format(D); }
    /**
     * ينفّذ العملية: dt.
     *
     * @param x الإحداثي الأفقي
     * @return نتيجة العملية
     */
    public static String dt(LocalDateTime x) { return x == null ? "" : x.format(DT); }
    /**
     * ينفّذ العملية: size.
     *
     * @param b المعامل الثاني
     * @return نتيجة العملية
     */
    public static String size(long b) {
        if (b < 1024) return b + " بايت";
        if (b < 1024 * 1024) return String.format("%.1f ك.ب", b / 1024.0);
        return String.format("%.1f م.ب", b / 1048576.0);
    }
    /**
     * ينفّذ العملية: money.
     *
     * @param x الإحداثي الأفقي
     * @return نتيجة العملية
     */
    public static String money(BigDecimal x) { return String.format("%,.2f", x == null ? BigDecimal.ZERO : x); }
}
