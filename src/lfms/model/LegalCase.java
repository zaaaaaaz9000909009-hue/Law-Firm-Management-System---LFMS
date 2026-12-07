package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** ملف القضية. */
public class LegalCase {
    private int id;
    private String caseNumber;
    private String title;
    private CaseType caseType;
    private Stage stage;
    private CaseStatus status;
    private int clientId;
    private String clientName;
    private Integer lawyerId;
    private String lawyerName;
    private String courtName;
    private String description;
    private String internalNotes;
    private LocalDate openedDate;
    private FeeType feeType;
    private BigDecimal feeValue = BigDecimal.ZERO;
    private BigDecimal claimAmount = BigDecimal.ZERO;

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
     * يعيد title.
     *
     * @return قيمة title
     */
    public String getTitle() { return title; }
    /**
     * يضبط title.
     *
     * @param title العنوان
     */
    public void setTitle(String title) { this.title = title; }
    /**
     * يعيد case type.
     *
     * @return قيمة case type
     */
    public CaseType getCaseType() { return caseType; }
    /**
     * يضبط case type.
     *
     * @param caseType قيمة caseType
     */
    public void setCaseType(CaseType caseType) { this.caseType = caseType; }
    /**
     * يعيد stage.
     *
     * @return قيمة stage
     */
    public Stage getStage() { return stage; }
    /**
     * يضبط stage.
     *
     * @param stage قيمة stage
     */
    public void setStage(Stage stage) { this.stage = stage; }
    /**
     * يعيد status.
     *
     * @return قيمة status
     */
    public CaseStatus getStatus() { return status; }
    /**
     * يضبط status.
     *
     * @param status قيمة status
     */
    public void setStatus(CaseStatus status) { this.status = status; }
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
     * يعيد lawyer id.
     *
     * @return قيمة lawyer id
     */
    public Integer getLawyerId() { return lawyerId; }
    /**
     * يضبط lawyer id.
     *
     * @param lawyerId قيمة lawyerId
     */
    public void setLawyerId(Integer lawyerId) { this.lawyerId = lawyerId; }
    /**
     * يعيد lawyer name.
     *
     * @return قيمة lawyer name
     */
    public String getLawyerName() { return lawyerName; }
    /**
     * يضبط lawyer name.
     *
     * @param lawyerName قيمة lawyerName
     */
    public void setLawyerName(String lawyerName) { this.lawyerName = lawyerName; }
    /**
     * يعيد court name.
     *
     * @return قيمة court name
     */
    public String getCourtName() { return courtName; }
    /**
     * يضبط court name.
     *
     * @param courtName قيمة courtName
     */
    public void setCourtName(String courtName) { this.courtName = courtName; }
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
     * يعيد internal notes.
     *
     * @return قيمة internal notes
     */
    public String getInternalNotes() { return internalNotes; }
    /**
     * يضبط internal notes.
     *
     * @param internalNotes قيمة internalNotes
     */
    public void setInternalNotes(String internalNotes) { this.internalNotes = internalNotes; }
    /**
     * يعيد opened date.
     *
     * @return قيمة opened date
     */
    public LocalDate getOpenedDate() { return openedDate; }
    /**
     * يضبط opened date.
     *
     * @param openedDate قيمة openedDate
     */
    public void setOpenedDate(LocalDate openedDate) { this.openedDate = openedDate; }
    /**
     * يعيد fee type.
     *
     * @return قيمة fee type
     */
    public FeeType getFeeType() { return feeType; }
    /**
     * يضبط fee type.
     *
     * @param feeType قيمة feeType
     */
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }
    /**
     * يعيد fee value.
     *
     * @return قيمة fee value
     */
    public BigDecimal getFeeValue() { return feeValue; }
    /**
     * يضبط fee value.
     *
     * @param feeValue قيمة feeValue
     */
    public void setFeeValue(BigDecimal feeValue) { this.feeValue = feeValue; }
    /**
     * يعيد claim amount.
     *
     * @return قيمة claim amount
     */
    public BigDecimal getClaimAmount() { return claimAmount; }
    /**
     * يضبط claim amount.
     *
     * @param claimAmount قيمة claimAmount
     */
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }

    @Override public String toString() { return caseNumber + " - " + title; }

    /** رقم إصدار السجل للقفل المتفائل: يزيد مع كل تعديل ويكشف التعديل المتزامن من مستخدم آخر */
    private int version;

    /**
     * يعيد version.
     *
     * @return قيمة version
     */
    public int getVersion() { return version; }
    /**
     * يضبط version.
     *
     * @param version قيمة version
     */
    public void setVersion(int version) { this.version = version; }
}
