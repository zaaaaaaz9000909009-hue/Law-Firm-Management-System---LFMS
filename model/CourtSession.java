package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** جلسة قضائية. */
public class CourtSession {
    private int id;
    private int caseId;
    private String caseNumber;
    private LocalDateTime sessionDate;
    private String courtName;
    private String hall;
    private String circuit;
    private String judgeName;
    private Decision decision;
    private String decisionNotes;
    private LocalDate appealDeadline;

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
     * يعيد session date.
     *
     * @return قيمة session date
     */
    public LocalDateTime getSessionDate() { return sessionDate; }
    /**
     * يضبط session date.
     *
     * @param sessionDate قيمة sessionDate
     */
    public void setSessionDate(LocalDateTime sessionDate) { this.sessionDate = sessionDate; }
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
     * يعيد hall.
     *
     * @return قيمة hall
     */
    public String getHall() { return hall; }
    /**
     * يضبط hall.
     *
     * @param hall قيمة hall
     */
    public void setHall(String hall) { this.hall = hall; }
    /**
     * يعيد circuit.
     *
     * @return قيمة circuit
     */
    public String getCircuit() { return circuit; }
    /**
     * يضبط circuit.
     *
     * @param circuit قيمة circuit
     */
    public void setCircuit(String circuit) { this.circuit = circuit; }
    /**
     * يعيد judge name.
     *
     * @return قيمة judge name
     */
    public String getJudgeName() { return judgeName; }
    /**
     * يضبط judge name.
     *
     * @param judgeName قيمة judgeName
     */
    public void setJudgeName(String judgeName) { this.judgeName = judgeName; }
    /**
     * يعيد decision.
     *
     * @return قيمة decision
     */
    public Decision getDecision() { return decision; }
    /**
     * يضبط decision.
     *
     * @param decision القرار
     */
    public void setDecision(Decision decision) { this.decision = decision; }
    /**
     * يعيد decision notes.
     *
     * @return قيمة decision notes
     */
    public String getDecisionNotes() { return decisionNotes; }
    /**
     * يضبط decision notes.
     *
     * @param decisionNotes قيمة decisionNotes
     */
    public void setDecisionNotes(String decisionNotes) { this.decisionNotes = decisionNotes; }
    /**
     * يعيد appeal deadline.
     *
     * @return قيمة appeal deadline
     */
    public LocalDate getAppealDeadline() { return appealDeadline; }
    /**
     * يضبط appeal deadline.
     *
     * @param appealDeadline قيمة appealDeadline
     */
    public void setAppealDeadline(LocalDate appealDeadline) { this.appealDeadline = appealDeadline; }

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
