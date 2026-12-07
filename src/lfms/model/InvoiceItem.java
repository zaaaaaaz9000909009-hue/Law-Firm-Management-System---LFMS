package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** بند في الفاتورة (أتعاب أو مصروف قضائي). */
public class InvoiceItem {
    private int id;
    private String description;
    private boolean expense;
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * يعيد id.
     *
     * @return قيمة id
     */
    public int getId() { return id; }
    /**
     * يضبط id.
     *
     * @param id رقم السجل
     */
    public void setId(int id) { this.id = id; }
    /**
     * يعيد description.
     *
     * @return قيمة description
     */
    public String getDescription() { return description; }
    /**
     * يضبط description.
     *
     * @param description قيمة description
     */
    public void setDescription(String description) { this.description = description; }
    /**
     * يتحقق مما إذا كان expense.
     *
     * @return true إن تحقق الشرط
     */
    public boolean isExpense() { return expense; }
    /**
     * يضبط expense.
     *
     * @param expense قيمة expense
     */
    public void setExpense(boolean expense) { this.expense = expense; }
    /**
     * يعيد amount.
     *
     * @return قيمة amount
     */
    public BigDecimal getAmount() { return amount; }
    /**
     * يضبط amount.
     *
     * @param amount المبلغ
     */
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
