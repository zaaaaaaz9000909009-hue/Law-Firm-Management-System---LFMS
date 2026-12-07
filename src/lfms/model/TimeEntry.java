package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** ساعات عمل محامٍ على قضية (للأتعاب بالساعات). */
public class TimeEntry {
    private int id;
    private int caseId;
    private int userId;
    private LocalDate workDate;
    private BigDecimal hours;
    private String description;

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
     * يعيد user id.
     *
     * @return قيمة user id
     */
    public int getUserId() { return userId; }
    /**
     * يضبط user id.
     *
     * @param userId رقم المستخدم
     */
    public void setUserId(int userId) { this.userId = userId; }
    /**
     * يعيد work date.
     *
     * @return قيمة work date
     */
    public LocalDate getWorkDate() { return workDate; }
    /**
     * يضبط work date.
     *
     * @param workDate قيمة workDate
     */
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    /**
     * يعيد hours.
     *
     * @return قيمة hours
     */
    public BigDecimal getHours() { return hours; }
    /**
     * يضبط hours.
     *
     * @param hours عدد الساعات
     */
    public void setHours(BigDecimal hours) { this.hours = hours; }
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
}
