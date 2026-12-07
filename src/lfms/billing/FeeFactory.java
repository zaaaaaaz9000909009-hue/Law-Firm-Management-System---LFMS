package lfms.billing;

import java.math.BigDecimal;
import lfms.model.LegalCase;

/** نمط Factory: يختار الاستراتيجية المناسبة حسب نوع أتعاب القضية. */
public final class FeeFactory {
    private FeeFactory() { }

    /**
     * ينشئ.
     *
     * @param c الكائن المطلوب
     * @param unbilledHours قيمة unbilledHours
     * @return نتيجة العملية
     */
    public static FeeStrategy create(LegalCase c, BigDecimal unbilledHours) {
        BigDecimal value = nz(c.getFeeValue());
        switch (c.getFeeType()) {
            case PERCENTAGE: return new PercentageFee(nz(c.getClaimAmount()), value);
            case HOURLY:     return new HourlyFee(value, nz(unbilledHours));
            default:         return new FixedFee(value);
        }
    }

    private static BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
