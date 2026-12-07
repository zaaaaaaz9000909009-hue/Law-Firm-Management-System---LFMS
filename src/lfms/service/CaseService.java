package lfms.service;

import java.util.List;
import lfms.dao.AuditDao;
import lfms.dao.CaseDao;
import lfms.exception.ValidationException;
import lfms.model.LegalCase;
import lfms.model.Permission;
import lfms.util.Validators;

/** منطق القضايا: فتح القضية وتعديلها وتقدمها وفريقها، مع فحص الصلاحية والمدخلات. */
public class CaseService {
    private final CaseDao dao = new CaseDao();

    /**
     * يفتح قضية جديدة ويولّد رقمها.
     *
     * @param c القضية
     * @return رقم السجل
     */
    public int create(LegalCase c) {
        Guard.require(Permission.CASES_CREATE);
        validate(c);
        int id = dao.insert(c);
        AuditDao.log("فتح قضية", c.getCaseNumber());
        return id;
    }

    /**
     * تعديل كامل (يحتاج صلاحية تعديل القضايا).
     *
     * @param c القضية
     * @throws lfms.exception.StaleDataException إن عدّلها مستخدم آخر
     */
    public void update(LegalCase c) {
        Guard.require(Permission.CASES_EDIT);
        validate(c);
        dao.update(c);
        AuditDao.log("تعديل قضية", c.getCaseNumber());
    }

    /**
     * تعديل محدود: الدرجة والحالة والملاحظات الداخلية (للمحامي).
     *
     * @param c القضية
     */
    public void updateProgress(LegalCase c) {
        Guard.require(Permission.CASES_PROGRESS);
        dao.updateProgress(c);
        AuditDao.log("تعديل قضية", c.getCaseNumber());
    }

    /**
     * @param c القضية المراد حذفها مع جلساتها ومستنداتها
     */
    public void delete(LegalCase c) {
        Guard.require(Permission.CASES_DELETE);
        dao.delete(c.getId());
        AuditDao.log("حذف قضية", c.getCaseNumber());
    }

    /**
     * @param caseId  رقم القضية
     * @param userIds أرقام أعضاء الفريق القانوني
     */
    public void setTeam(int caseId, List<Integer> userIds) {
        Guard.require(Permission.CASES_ASSIGN);
        dao.setTeam(caseId, userIds);
        AuditDao.log("تعيين فريق القضية", "قضية #" + caseId);
    }

    private void validate(LegalCase c) {
        c.setTitle(Validators.required(c.getTitle(), "عنوان القضية"));
        if (c.getClientId() <= 0) throw new ValidationException("اختر الموكل");
        Validators.nonNegative(c.getFeeValue(), "قيمة الأتعاب");
        Validators.nonNegative(c.getClaimAmount(), "قيمة المطالبة");
    }
}
