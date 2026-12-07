package lfms.service;

import java.time.LocalDateTime;
import lfms.dao.AuditDao;
import lfms.dao.SessionDao;
import lfms.model.CourtSession;
import lfms.model.Enums.Decision;
import lfms.model.Permission;
import lfms.exception.ValidationException;
import lfms.util.AppConfig;

/** منطق الجلسات: تسجيل القرار + جدولة الجلسة القادمة تلقائياً + حساب أجل الطعن. */
public class SessionService {
    private final SessionDao dao = new SessionDao();

    /**
     * يحفظ جلسة جديدة أو معدّلة.
     *
     * @param s الجلسة
     * @throws ValidationException إن لم تُحدَّد القضية أو التاريخ
     * @throws lfms.exception.StaleDataException إن عدّلها مستخدم آخر
     */
    public void save(CourtSession s) {
        Guard.require(Permission.SESSIONS_MANAGE);
        if (s.getCaseId() <= 0 || s.getSessionDate() == null) throw new ValidationException("حدد القضية وتاريخ الجلسة");
        if (s.getId() == 0) dao.insert(s); else dao.update(s);
        AuditDao.log("حفظ جلسة", s.getCaseNumber());
    }

    /**
     * تسجيل قرار الجلسة.
     * - تأجيل / استدعاء شهود: تُنشأ جلسة جديدة تلقائياً في التاريخ المحدد بنفس القاعة والدائرة.
     * - صدور حكم: يُحسب آخر موعد للطعن تلقائياً (فيظهر في التنبيهات).
     *
     * @param s الكائن المطلوب
     * @param decision القرار
     * @param notes الملاحظات
     * @param nextDate موعد الجلسة القادمة أو null
     */
    public void recordDecision(CourtSession s, Decision decision, String notes, LocalDateTime nextDate) {
        Guard.require(Permission.SESSIONS_DECIDE);
        s.setDecision(decision);
        s.setDecisionNotes(notes);
        if (decision == Decision.JUDGMENT)
            s.setAppealDeadline(s.getSessionDate().toLocalDate().plusDays(AppConfig.APPEAL_DAYS));
        CourtSession next = null;
        if (nextDate != null && decision != Decision.JUDGMENT) {
            next = new CourtSession();
            next.setCaseId(s.getCaseId());
            next.setSessionDate(nextDate);
            next.setCourtName(s.getCourtName());
            next.setHall(s.getHall());
            next.setCircuit(s.getCircuit());
            next.setJudgeName(s.getJudgeName());
            next.setDecision(Decision.PENDING);
        }
        dao.updateAndInsertNext(s, next);   // تحديث القرار وإنشاء الجلسة التالية في معاملة واحدة
        AuditDao.log("تسجيل قرار جلسة", s.getCaseNumber() + " - " + decision);
    }

    /**
     * @param s الجلسة المراد حذفها
     */
    public void delete(CourtSession s) {
        Guard.require(Permission.SESSIONS_DELETE);
        dao.delete(s.getId());
        AuditDao.log("حذف جلسة", s.getCaseNumber());
    }
}
