package lfms.billing;

import java.math.BigDecimal;
import lfms.util.Fmt;

/** أتعاب بالساعات المفوترة: سعر الساعة × عدد الساعات غير المفوترة. */
public class HourlyFee implements FeeStrategy {
    private final BigDecimal rate, hours;
    /**
     * ينشئ كائن HourlyFee.
     *
     * @param rate قيمة rate
     * @param hours عدد الساعات
     */
    public HourlyFee(BigDecimal rate, BigDecimal hours) { this.rate = rate; this.hours = hours; }
    @Override public BigDecimal calculate() { return rate.multiply(hours); }
    @Override public String describe() { return hours + " ساعة × " + Fmt.money(rate); }
}
