package lfms.dao;

import java.util.ArrayList;
import java.util.List;
import lfms.model.Enums.*;
import lfms.model.LegalCase;
import lfms.model.User;
import lfms.util.CryptoUtil;

/** الفئة CaseDao ضمن طبقة الوصول للبيانات (DAO). */
public class CaseDao extends BaseDao {
    private static final String SEL = "SELECT c.*, cl.full_name AS client_name, u.full_name AS lawyer_name "
            + "FROM cases c JOIN clients cl ON cl.id=c.client_id LEFT JOIN users u ON u.id=c.lawyer_id ";

    private final RowMapper<LegalCase> mapper = rs -> {
        LegalCase c = new LegalCase();
        c.setId(rs.getInt("id"));
        c.setCaseNumber(rs.getString("case_number"));
        c.setTitle(rs.getString("title"));
        c.setCaseType(CaseType.valueOf(rs.getString("case_type")));
        c.setStage(Stage.valueOf(rs.getString("stage")));
        c.setStatus(CaseStatus.valueOf(rs.getString("status")));
        c.setClientId(rs.getInt("client_id"));
        c.setClientName(rs.getString("client_name"));
        c.setLawyerId(intOrNull(rs, "lawyer_id"));
        c.setLawyerName(rs.getString("lawyer_name"));
        c.setCourtName(rs.getString("court_name"));
        c.setDescription(rs.getString("description"));
        c.setInternalNotes(CryptoUtil.decrypt(rs.getString("internal_notes")));
        c.setOpenedDate(date(rs, "opened_date"));
        c.setFeeType(FeeType.valueOf(rs.getString("fee_type")));
        c.setFeeValue(rs.getBigDecimal("fee_value"));
        c.setClaimAmount(rs.getBigDecimal("claim_amount"));
        c.setVersion(rs.getInt("version"));
        return c;
    };

    /**
     * البحث حسب رقم القضية أو العنوان أو اسم الموكل، مع تطبيق صلاحية رؤية المستخدم
     *
     * @param q نص البحث
     * @param viewer المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)
     * @return نتيجة العملية
     */
    public List<LegalCase> search(String q, User viewer) {
        String l = "%" + q + "%";
        List<Object> p = new ArrayList<>();
        p.add(l); p.add(l); p.add(l);
        String sql = SEL + "WHERE (c.case_number LIKE ? OR c.title LIKE ? OR cl.full_name LIKE ?)"
                + scope(viewer, "c", p) + " ORDER BY c.id DESC";
        return list(sql, mapper, p.toArray());
    }

    /**
     * يضيف قضية ويولّد رقمها الفريد (مثل CS-2026-0001) داخل معاملة واحدة، فلا تبقى قضية برقم مؤقت إن فشلت الخطوة الثانية.
     *
     * @param c القضية الجديدة
     * @return رقم السجل
     */
    public int insert(LegalCase c) {
        return inTransaction(tx -> {
            int id = tx.insert("INSERT INTO cases(case_number,title,case_type,stage,status,client_id,lawyer_id,court_name,description,"
                            + "internal_notes,opened_date,fee_type,fee_value,claim_amount) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    "TMP-" + System.nanoTime(), c.getTitle(), c.getCaseType(), c.getStage(), c.getStatus(), c.getClientId(),
                    c.getLawyerId(), c.getCourtName(), c.getDescription(), CryptoUtil.encrypt(c.getInternalNotes()),
                    c.getOpenedDate(), c.getFeeType(), c.getFeeValue(), c.getClaimAmount());
            String num = "CS-" + c.getOpenedDate().getYear() + "-" + String.format("%04d", id);
            tx.update("UPDATE cases SET case_number=? WHERE id=?", num, id);
            c.setId(id);
            c.setCaseNumber(num);
            return id;
        });
    }

    /**
     * تعديل كامل لبيانات القضية بقفل متفائل.
     *
     * @param c القضية (برقم الإصدار الذي قُرئت به)
     * @throws lfms.exception.StaleDataException إن عدّلها مستخدم آخر أثناء ذلك
     */
    public void update(LegalCase c) {
        execVersioned("UPDATE cases SET title=?,case_type=?,stage=?,status=?,client_id=?,lawyer_id=?,court_name=?,description=?,"
                        + "internal_notes=?,opened_date=?,fee_type=?,fee_value=?,claim_amount=?,version=version+1 WHERE id=? AND version=?",
                c.getTitle(), c.getCaseType(), c.getStage(), c.getStatus(), c.getClientId(), c.getLawyerId(), c.getCourtName(),
                c.getDescription(), CryptoUtil.encrypt(c.getInternalNotes()), c.getOpenedDate(), c.getFeeType(),
                c.getFeeValue(), c.getClaimAmount(), c.getId(), c.getVersion());
        c.setVersion(c.getVersion() + 1);
    }

    /**
     * تعديل محدود (للمحامي المساعد): الدرجة والحالة والملاحظات الداخلية فقط
     *
     * @param c الكائن المطلوب
     */
    public void updateProgress(LegalCase c) {
        execVersioned("UPDATE cases SET stage=?,status=?,internal_notes=?,version=version+1 WHERE id=? AND version=?",
                c.getStage(), c.getStatus(), CryptoUtil.encrypt(c.getInternalNotes()), c.getId(), c.getVersion());
        c.setVersion(c.getVersion() + 1);
    }

    /**
     * يحذف.
     *
     * @param id رقم السجل
     */
    public void delete(int id) { exec("DELETE FROM cases WHERE id=?", id); }

    /**
     * ينفّذ العملية: team ids.
     *
     * @param caseId رقم القضية
     * @return نتيجة العملية
     */
    public List<Integer> teamIds(int caseId) {
        return list("SELECT user_id FROM case_team WHERE case_id=?", rs -> rs.getInt(1), caseId);
    }

    /**
     * يستبدل فريق القضية بالكامل داخل معاملة واحدة (لا يبقى الفريق ناقصاً إن حدث خطأ)
     *
     * @param caseId رقم القضية
     * @param userIds قيمة userIds
     */
    public void setTeam(int caseId, List<Integer> userIds) {
        inTransaction(tx -> {
            tx.update("DELETE FROM case_team WHERE case_id=?", caseId);
            for (Integer uid : userIds) tx.insert("INSERT INTO case_team(case_id,user_id) VALUES(?,?)", caseId, uid);
            return null;
        });
    }
}
