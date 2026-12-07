package lfms.billing;

import java.math.BigDecimal;
import lfms.util.Fmt;

/** أتعاب مقطوعة: مبلغ ثابت متفق عليه. */
public class FixedFee implements FeeStrategy {
    private final BigDecimal amount;
    /**
     * ينشئ كائن FixedFee.
     *
     * @param amount المبلغ
     */
    public FixedFee(BigDecimal amount) { this.amount = amount; }
    @Override public BigDecimal calculate() { return amount; }
    @Override public String describe() { return "أتعاب مقطوعة " + Fmt.money(amount); }
}
