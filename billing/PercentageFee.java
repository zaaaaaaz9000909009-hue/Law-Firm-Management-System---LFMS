package lfms.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lfms.util.Fmt;

/** نسبة مئوية من قيمة المطالبة (أو المبلغ المحكوم به). */
public class PercentageFee implements FeeStrategy {
    private final BigDecimal claim, percent;
    /**
     * ينشئ كائن PercentageFee.
     *
     * @param claim قيمة claim
     * @param percent قيمة percent
     */
    public PercentageFee(BigDecimal claim, BigDecimal percent) { this.claim = claim; this.percent = percent; }
    @Override public BigDecimal calculate() {
        return claim.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
    @Override public String describe() { return percent + "% من قيمة المطالبة " + Fmt.money(claim); }
}
