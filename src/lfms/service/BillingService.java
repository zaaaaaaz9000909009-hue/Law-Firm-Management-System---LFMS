package lfms.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lfms.billing.FeeFactory;
import lfms.billing.FeeStrategy;
import lfms.dao.AuditDao;
import lfms.dao.BillingDao;
import lfms.model.*;
import lfms.model.Enums.FeeType;
import lfms.exception.BusinessRuleException;
import lfms.exception.ValidationException;
import lfms.util.AppSession;
import lfms.util.Fmt;

/** منطق الأتعاب والفواتير والدفعات. */
public class BillingService {
    private final BillingDao dao = new BillingDao();

    private FeeStrategy strategy(LegalCase c) { return FeeFactory.create(c, dao.unbilledHours(c.getId())); }

    /**
     * يقترح fee.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public BigDecimal suggestedFee(LegalCase c) { return strategy(c).calculate(); }
    /**
     * ينفّذ العملية: fee description.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public String feeDescription(LegalCase c)   { return strategy(c).describe(); }

    /**
     * ينشئ invoice.
     *
     * @param c الكائن المطلوب
     * @param fee قيمة الأتعاب
     * @param expenses بنود المصروفات
     * @param notes الملاحظات
     * @return نتيجة العملية
     */
    public Invoice createInvoice(LegalCase c, BigDecimal fee, List<InvoiceItem> expenses, String notes) {
        Guard.require(Permission.INVOICES_ISSUE);
        if (fee.signum() < 0) throw new ValidationException("قيمة الأتعاب غير صحيحة");
        Invoice inv = new Invoice();
        inv.setCaseId(c.getId());
        inv.setClientId(c.getClientId());
        inv.setIssueDate(LocalDate.now());
        inv.setNotes(notes);

        InvoiceItem feeItem = new InvoiceItem();
        feeItem.setDescription("أتعاب المحاماة - " + feeDescription(c));
        feeItem.setAmount(fee);
        inv.getItems().add(feeItem);
        inv.getItems().addAll(expenses);

        BigDecimal exp = BigDecimal.ZERO;
        for (InvoiceItem e : expenses) exp = exp.add(e.getAmount());
        inv.setFeeAmount(fee);
        inv.setExpensesAmount(exp);
        inv.setTotal(fee.add(exp));

        dao.createInvoice(inv, c.getFeeType() == FeeType.HOURLY);
        AuditDao.log("إصدار فاتورة", inv.getInvoiceNumber() + " - " + Fmt.money(inv.getTotal()));
        return inv;
    }

    /**
     * يضيف payment.
     *
     * @param inv الفاتورة
     * @param amount المبلغ
     * @param method طريقة الدفع
     * @return نتيجة العملية
     */
    public Payment addPayment(Invoice inv, BigDecimal amount, String method) {
        Guard.require(Permission.PAYMENTS_RECORD);
        if (amount.signum() <= 0) throw new ValidationException("المبلغ يجب أن يكون أكبر من صفر");
        if (amount.compareTo(inv.getBalance()) > 0) throw new BusinessRuleException("المبلغ أكبر من المتبقي على الفاتورة (" + Fmt.money(inv.getBalance()) + ")");
        Payment p = new Payment();
        p.setInvoiceId(inv.getId());
        p.setAmount(amount);
        p.setPayDate(LocalDate.now());
        p.setMethod(method);
        p.setReceivedBy(AppSession.getUser().getFullName());
        dao.addPayment(p);
        AuditDao.log("تسجيل دفعة", inv.getInvoiceNumber() + " - " + Fmt.money(amount) + " - " + p.getReceiptNumber());
        return p;
    }
}
