package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** فاتورة أتعاب ومصاريف. */
public class Invoice {
    private int id;
    private String invoiceNumber;
    private int caseId;
    private String caseNumber;
    private int clientId;
    private String clientName;
    private LocalDate issueDate;
    private BigDecimal feeAmount = BigDecimal.ZERO;
    private BigDecimal expensesAmount = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private BigDecimal paid = BigDecimal.ZERO;
    private InvoiceStatus status;
    private String notes;
    private List<InvoiceItem> items = new ArrayList<>();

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
     * يعيد invoice number.
     *
     * @return قيمة invoice number
     */
    public String getInvoiceNumber() { return invoiceNumber; }
    /**
     * يضبط invoice number.
     *
     * @param invoiceNumber قيمة invoiceNumber
     */
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    /**
     * يعيد case id.
     *
     * @return قيمة case id
     */
    public int getCaseId() { return caseId; }
    /**
     * يضبط case id.
     *
     * @param caseId رقم القضية
     */
    public void setCaseId(int caseId) { this.caseId = caseId; }
    /**
     * يعيد case number.
     *
     * @return قيمة case number
     */
    public String getCaseNumber() { return caseNumber; }
    /**
     * يضبط case number.
     *
     * @param caseNumber قيمة caseNumber
     */
    public void setCaseNumber(String caseNumber) { this.caseNumber = caseNumber; }
    /**
     * يعيد client id.
     *
     * @return قيمة client id
     */
    public int getClientId() { return clientId; }
    /**
     * يضبط client id.
     *
     * @param clientId رقم الموكل
     */
    public void setClientId(int clientId) { this.clientId = clientId; }
    /**
     * يعيد client name.
     *
     * @return قيمة client name
     */
    public String getClientName() { return clientName; }
    /**
     * يضبط client name.
     *
     * @param clientName قيمة clientName
     */
    public void setClientName(String clientName) { this.clientName = clientName; }
    /**
     * يعيد issue date.
     *
     * @return قيمة issue date
     */
    public LocalDate getIssueDate() { return issueDate; }
    /**
     * يضبط issue date.
     *
     * @param issueDate قيمة issueDate
     */
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    /**
     * يعيد fee amount.
     *
     * @return قيمة fee amount
     */
    public BigDecimal getFeeAmount() { return feeAmount; }
    /**
     * يضبط fee amount.
     *
     * @param feeAmount قيمة feeAmount
     */
    public void setFeeAmount(BigDecimal feeAmount) { this.feeAmount = feeAmount; }
    /**
     * يعيد expenses amount.
     *
     * @return قيمة expenses amount
     */
    public BigDecimal getExpensesAmount() { return expensesAmount; }
    /**
     * يضبط expenses amount.
     *
     * @param expensesAmount قيمة expensesAmount
     */
    public void setExpensesAmount(BigDecimal expensesAmount) { this.expensesAmount = expensesAmount; }
    /**
     * يعيد total.
     *
     * @return قيمة total
     */
    public BigDecimal getTotal() { return total; }
    /**
     * يضبط total.
     *
     * @param total قيمة total
     */
    public void setTotal(BigDecimal total) { this.total = total; }
    /**
     * يعيد paid.
     *
     * @return قيمة paid
     */
    public BigDecimal getPaid() { return paid; }
    /**
     * يضبط paid.
     *
     * @param paid قيمة paid
     */
    public void setPaid(BigDecimal paid) { this.paid = paid; }
    /**
     * يعيد status.
     *
     * @return قيمة status
     */
    public InvoiceStatus getStatus() { return status; }
    /**
     * يضبط status.
     *
     * @param status قيمة status
     */
    public void setStatus(InvoiceStatus status) { this.status = status; }
    /**
     * يعيد notes.
     *
     * @return قيمة notes
     */
    public String getNotes() { return notes; }
    /**
     * يضبط notes.
     *
     * @param notes الملاحظات
     */
    public void setNotes(String notes) { this.notes = notes; }
    /**
     * يعيد items.
     *
     * @return قيمة items
     */
    public List<InvoiceItem> getItems() { return items; }
    /**
     * يضبط items.
     *
     * @param items العناصر
     */
    public void setItems(List<InvoiceItem> items) { this.items = items; }

    /**
     * يعيد balance.
     *
     * @return قيمة balance
     */
    public BigDecimal getBalance() { return total.subtract(paid); }
}
