package lfms.service;

import java.util.ArrayList;
import java.util.List;
import lfms.dao.SessionDao;
import lfms.model.CourtSession;
import lfms.model.Role;
import lfms.model.User;
import lfms.util.AppConfig;
import lfms.util.Fmt;

/** نظام التنبيهات: جلسات قريبة وآجال الطعن والاستئناف، مفلترة حسب صلاحيات المستخدم. */
public class AlertService {
    private final SessionDao dao = new SessionDao();

    /**
     * ينفّذ العملية: alerts.
     *
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @return نتيجة العملية
     */
    public List<String> alerts(User viewer) {
        List<String> out = new ArrayList<>();
        for (CourtSession s : dao.upcoming(viewer, AppConfig.ALERT_SESSION_DAYS))
            out.add("جلسة قريبة: القضية " + s.getCaseNumber() + " بتاريخ " + Fmt.dt(s.getSessionDate())
                    + " - " + nz(s.getCourtName()) + " / قاعة " + nz(s.getHall()));
        for (CourtSession s : dao.appealDeadlines(viewer, AppConfig.ALERT_APPEAL_DAYS))
                out.add("آخر موعد للطعن/الاستئناف: القضية " + s.getCaseNumber() + " بتاريخ " + Fmt.d(s.getAppealDeadline()));
        return out;
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
