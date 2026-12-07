package lfms.billing;

import java.math.BigDecimal;

/**
 * نمط Strategy: واجهة (Interface) لطريقة احتساب الأتعاب.
 * كل طريقة (مقطوعة / نسبة / ساعات) فئة مستقلة تنفذ نفس الواجهة => تعدد الأشكال (Polymorphism).
 */
public interface FeeStrategy {
    BigDecimal calculate();
    String describe();
}
