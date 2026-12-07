package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** مستند قانوني. كل إصدار جديد هو سجل جديد بنفس docGroup (Version Control). */
public class LegalDocument {
    private int id;
    private int caseId;
    private String caseNumber;
    private String docGroup;
    private int versionNo;
    private String title;
    private DocType docType;
    private String filePath;
    private String originalName;
    private long sizeBytes;
    private String source;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
    private String changeNote;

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
     * يعيد doc group.
     *
     * @return قيمة doc group
     */
    public String getDocGroup() { return docGroup; }
    /**
     * يضبط doc group.
     *
     * @param docGroup قيمة docGroup
     */
    public void setDocGroup(String docGroup) { this.docGroup = docGroup; }
    /**
     * يعيد version no.
     *
     * @return قيمة version no
     */
    public int getVersionNo() { return versionNo; }
    /**
     * يضبط version no.
     *
     * @param versionNo قيمة versionNo
     */
    public void setVersionNo(int versionNo) { this.versionNo = versionNo; }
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
     * يعيد doc type.
     *
     * @return قيمة doc type
     */
    public DocType getDocType() { return docType; }
    /**
     * يضبط doc type.
     *
     * @param docType قيمة docType
     */
    public void setDocType(DocType docType) { this.docType = docType; }
    /**
     * يعيد file path.
     *
     * @return قيمة file path
     */
    public String getFilePath() { return filePath; }
    /**
     * يضبط file path.
     *
     * @param filePath قيمة filePath
     */
    public void setFilePath(String filePath) { this.filePath = filePath; }
    /**
     * يعيد original name.
     *
     * @return قيمة original name
     */
    public String getOriginalName() { return originalName; }
    /**
     * يضبط original name.
     *
     * @param originalName قيمة originalName
     */
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    /**
     * يعيد size bytes.
     *
     * @return قيمة size bytes
     */
    public long getSizeBytes() { return sizeBytes; }
    /**
     * يضبط size bytes.
     *
     * @param sizeBytes قيمة sizeBytes
     */
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    /**
     * يعيد source.
     *
     * @return قيمة source
     */
    public String getSource() { return source; }
    /**
     * يضبط source.
     *
     * @param source مصدر المستند
     */
    public void setSource(String source) { this.source = source; }
    /**
     * يعيد uploaded by.
     *
     * @return قيمة uploaded by
     */
    public String getUploadedBy() { return uploadedBy; }
    /**
     * يضبط uploaded by.
     *
     * @param uploadedBy قيمة uploadedBy
     */
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    /**
     * يعيد uploaded at.
     *
     * @return قيمة uploaded at
     */
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    /**
     * يضبط uploaded at.
     *
     * @param uploadedAt قيمة uploadedAt
     */
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
    /**
     * يعيد change note.
     *
     * @return قيمة change note
     */
    public String getChangeNote() { return changeNote; }
    /**
     * يضبط change note.
     *
     * @param changeNote ملاحظة التغيير
     */
    public void setChangeNote(String changeNote) { this.changeNote = changeNote; }
}
