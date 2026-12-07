package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** دفعة مالية مقبوضة. */
public class Payment {
    private int id;
    private int invoiceId;
    private BigDecimal amount;
    private LocalDate payDate;
    private String method;
    private String receiptNumber;
    private String receivedBy;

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
     * يعيد invoice id.
     *
     * @return قيمة invoice id
     */
    public int getInvoiceId() { return invoiceId; }
    /**
     * يضبط invoice id.
     *
     * @param invoiceId رقم الفاتورة
     */
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }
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
    /**
     * يعيد pay date.
     *
     * @return قيمة pay date
     */
    public LocalDate getPayDate() { return payDate; }
    /**
     * يضبط pay date.
     *
     * @param payDate قيمة payDate
     */
    public void setPayDate(LocalDate payDate) { this.payDate = payDate; }
    /**
     * يعيد method.
     *
     * @return قيمة method
     */
    public String getMethod() { return method; }
    /**
     * يضبط method.
     *
     * @param method طريقة الدفع
     */
    public void setMethod(String method) { this.method = method; }
    /**
     * يعيد receipt number.
     *
     * @return قيمة receipt number
     */
    public String getReceiptNumber() { return receiptNumber; }
    /**
     * يضبط receipt number.
     *
     * @param receiptNumber قيمة receiptNumber
     */
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    /**
     * يعيد received by.
     *
     * @return قيمة received by
     */
    public String getReceivedBy() { return receivedBy; }
    /**
     * يضبط received by.
     *
     * @param receivedBy قيمة receivedBy
     */
    public void setReceivedBy(String receivedBy) { this.receivedBy = receivedBy; }
}
