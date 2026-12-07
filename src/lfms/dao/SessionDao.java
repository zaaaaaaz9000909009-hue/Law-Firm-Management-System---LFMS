package lfms.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lfms.exception.StaleDataException;
import lfms.model.CourtSession;
import lfms.model.Enums.Decision;
import lfms.model.User;

/** الفئة SessionDao ضمن طبقة الوصول للبيانات (DAO). */
public class SessionDao extends BaseDao {
    private static final String SEL = "SELECT s.*, c.case_number FROM court_sessions s JOIN cases c ON c.id=s.case_id ";

    private final RowMapper<CourtSession> mapper = rs -> {
        CourtSession s = new CourtSession();
        s.setId(rs.getInt("id"));
        s.setCaseId(rs.getInt("case_id"));
        s.setCaseNumber(rs.getString("case_number"));
        s.setSessionDate(dateTime(rs, "session_date"));
        s.setCourtName(rs.getString("court_name"));
        s.setHall(rs.getString("hall"));
        s.setCircuit(rs.getString("circuit"));
        s.setJudgeName(rs.getString("judge_name"));
        s.setDecision(Decision.valueOf(rs.getString("decision")));
        s.setDecisionNotes(rs.getString("decision_notes"));
        s.setAppealDeadline(date(rs, "appeal_deadline"));
        s.setVersion(rs.getInt("version"));
        return s;
    };

    /**
     * يبحث عن.
     *
     * @param q نص البحث
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @return نتيجة العملية
     */
    public List<CourtSession> search(String q, User viewer) {
        String l = "%" + q + "%";
        List<Object> p = new ArrayList<>();
        p.add(l); p.add(l); p.add(l); p.add(l);
        String sql = SEL + "WHERE (c.case_number LIKE ? OR c.title LIKE ? OR s.court_name LIKE ? OR s.judge_name LIKE ?)"
                + scope(viewer, "c", p) + " ORDER BY s.session_date DESC";
        return list(sql, mapper, p.toArray());
    }

    /**
     * الجلسات القادمة التي لم يصدر فيها قرار بعد (للتنبيهات)
     *
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @param days عدد الأيام
     * @return نتيجة العملية
     */
    public List<CourtSession> upcoming(User viewer, int days) {
        List<Object> p = new ArrayList<>();
        p.add(LocalDateTime.now()); p.add(LocalDateTime.now().plusDays(days));
        String sql = SEL + "WHERE s.session_date BETWEEN ? AND ? AND s.decision='PENDING'" + scope(viewer, "c", p) + " ORDER BY s.session_date";
        return list(sql, mapper, p.toArray());
    }

    /**
     * آجال الطعن القريبة (للتنبيهات)
     *
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @param days عدد الأيام
     * @return نتيجة العملية
     */
    public List<CourtSession> appealDeadlines(User viewer, int days) {
        List<Object> p = new ArrayList<>();
        p.add(java.time.LocalDate.now());
        p.add(java.time.LocalDate.now().plusDays(days));
        String sql = SEL + "WHERE s.appeal_deadline BETWEEN ? AND ?"
                + scope(viewer, "c", p) + " ORDER BY s.appeal_deadline";
        return list(sql, mapper, p.toArray());
    }

    /**
     * يضيف.
     *
     * @param s الكائن المطلوب
     * @return نتيجة العملية
     */
    public int insert(CourtSession s) {
        return exec("INSERT INTO court_sessions(case_id,session_date,court_name,hall,circuit,judge_name,decision,decision_notes,appeal_deadline) VALUES(?,?,?,?,?,?,?,?,?)",
                s.getCaseId(), s.getSessionDate(), s.getCourtName(), s.getHall(), s.getCircuit(), s.getJudgeName(),
                s.getDecision(), s.getDecisionNotes(), s.getAppealDeadline());
    }

    /**
     * تعديل الجلسة بقفل متفائل.
     *
     * @param s الجلسة (برقم الإصدار الذي قُرئت به)
     * @throws lfms.exception.StaleDataException إن عدّلها مستخدم آخر أثناء ذلك
     */
    public void update(CourtSession s) {
        execVersioned("UPDATE court_sessions SET session_date=?,court_name=?,hall=?,circuit=?,judge_name=?,decision=?,decision_notes=?,appeal_deadline=?,version=version+1 WHERE id=? AND version=?",
                s.getSessionDate(), s.getCourtName(), s.getHall(), s.getCircuit(), s.getJudgeName(), s.getDecision(),
                s.getDecisionNotes(), s.getAppealDeadline(), s.getId(), s.getVersion());
        s.setVersion(s.getVersion() + 1);
    }

    /**
     * يسجّل قرار الجلسة وينشئ الجلسة التالية (إن وُجدت) في معاملة واحدة.
     *
     * @param s    الجلسة بعد ضبط قرارها
     * @param next الجلسة الجديدة أو null
     */
    public void updateAndInsertNext(CourtSession s, CourtSession next) {
        inTransaction(tx -> {
            if (tx.update("UPDATE court_sessions SET session_date=?,court_name=?,hall=?,circuit=?,judge_name=?,decision=?,decision_notes=?,appeal_deadline=?,version=version+1 WHERE id=? AND version=?",
                    s.getSessionDate(), s.getCourtName(), s.getHall(), s.getCircuit(), s.getJudgeName(), s.getDecision(),
                    s.getDecisionNotes(), s.getAppealDeadline(), s.getId(), s.getVersion()) == 0)
                throw new StaleDataException();
            if (next != null)
                tx.insert("INSERT INTO court_sessions(case_id,session_date,court_name,hall,circuit,judge_name,decision,decision_notes,appeal_deadline) VALUES(?,?,?,?,?,?,?,?,?)",
                        next.getCaseId(), next.getSessionDate(), next.getCourtName(), next.getHall(), next.getCircuit(),
                        next.getJudgeName(), next.getDecision(), next.getDecisionNotes(), next.getAppealDeadline());
            return null;
        });
        s.setVersion(s.getVersion() + 1);
    }

    /**
     * يحذف.
     *
     * @param id رقم السجل
     */
    public void delete(int id) { exec("DELETE FROM court_sessions WHERE id=?", id); }
}
