package lfms.tests;

/** إطار اختبار صغير بلا مكتبات خارجية (يعمل على أي جهاز): test() و eq() و isTrue() و throwsEx(). */
public final class MiniTest {
    private static int passed, failed;

    private MiniTest() { }

    /** يشغّل اختباراً ويطبع نتيجته */
    public static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("  [نجح] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  [فشل] " + name + " -> " + t);
        }
    }

    public static void isTrue(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void eq(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual))
            throw new AssertionError(msg + " (المتوقع: " + expected + " / الفعلي: " + actual + ")");
    }

    /** يتأكد أن الشيفرة ترمي الاستثناء المحدد (أو أحد أبنائه) */
    public static void throwsEx(Class<? extends Throwable> type, Runnable body, String msg) {
        try { body.run(); } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError(msg + " (رُمي " + t.getClass().getSimpleName() + " بدل " + type.getSimpleName() + ")");
        }
        throw new AssertionError(msg + " (لم يُرمَ أي استثناء)");
    }

    /** يطبع الملخص ويرجع عدد الإخفاقات */
    public static int summary() {
        System.out.println("\nالنتيجة: نجح " + passed + " / فشل " + failed);
        return failed;
    }
}
