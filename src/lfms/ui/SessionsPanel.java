package lfms.ui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import lfms.dao.CaseDao;
import lfms.dao.SessionDao;
import lfms.model.*;
import lfms.model.Enums.Decision;
import lfms.service.SessionService;
import lfms.util.Fmt;

/** الوحدة الثانية: جدولة الجلسات وتحديث القرارات (مع جدولة تلقائية للجلسة التالية). */
public class SessionsPanel extends AbstractCrudPanel {
    private final SessionDao dao = new SessionDao();
    private final CaseDao caseDao = new CaseDao();
    private final SessionService service = new SessionService();
    private List<CourtSession> rows = new ArrayList<>();

    /**
     * ينشئ كائن SessionsPanel.
     */
    public SessionsPanel() {
        super(true, "القضية", "تاريخ ووقت الجلسة", "المحكمة", "القاعة", "الدائرة", "القاضي", "القرار", "آخر موعد للطعن");
        setHeading("الجلسات", "جدول الجلسات القضائية وقراراتها ومواعيد الطعن");
        Role r = user.getRole();
        if (r.canManageSessions()) {
            addAction("جلسة جديدة", this::onAdd);
            addAction("تعديل الموعد", this::onEdit);
        }
        if (r.canUpdateDecisions()) addAction("تسجيل قرار الجلسة", this::onDecision);
        if (r.canDeleteSessions()) addAction("حذف", this::onDelete);
    }

    @Override
    protected void reload(String q) {
        rows = dao.search(q, user);
        model.setRowCount(0);
        for (CourtSession s : rows)
            model.addRow(new Object[]{s.getCaseNumber(), Fmt.dt(s.getSessionDate()), s.getCourtName(), s.getHall(),
                    s.getCircuit(), s.getJudgeName(), s.getDecision(), Fmt.d(s.getAppealDeadline())});
    }

    private void onAdd() {
        CourtSession s = new CourtSession();
        s.setDecision(Decision.PENDING);
        if (showForm(s, true)) { service.save(s); refresh(); }
    }

    private void onEdit() {
        int i = selected();
        if (i < 0) return;
        CourtSession s = rows.get(i);
        if (showForm(s, false)) { service.save(s); refresh(); }
    }

    private void onDelete() {
        int i = selected();
        if (i < 0) return;
        if (UI.confirm(this, "هل تريد حذف هذه الجلسة؟")) { service.delete(rows.get(i)); refresh(); }
    }

    private boolean showForm(CourtSession s, boolean isNew) {
        FormDialog d = new FormDialog(this, isNew ? "جلسة جديدة" : "تعديل موعد الجلسة");
        List<LegalCase> cases = caseDao.search("", user);
        JComboBox<LegalCase> caseBox = new JComboBox<>(cases.toArray(new LegalCase[0]));
        for (LegalCase c : cases) if (c.getId() == s.getCaseId()) caseBox.setSelectedItem(c);
        caseBox.setEnabled(isNew);
        JSpinner date = UI.dateTimeSpinner(s.getSessionDate());
        JTextField court = new JTextField(s.getCourtName());
        JTextField hall = new JTextField(s.getHall());
        JTextField circuit = new JTextField(s.getCircuit());
        JTextField judge = new JTextField(s.getJudgeName());
        if (isNew && caseBox.getSelectedItem() != null) court.setText(UI.nz(((LegalCase) caseBox.getSelectedItem()).getCourtName()));

        d.addRow("القضية *", caseBox);
        d.addRow("تاريخ ووقت الجلسة", date);
        d.addRow("المحكمة", court);
        d.addRow("القاعة", hall);
        d.addRow("الدائرة القضائية", circuit);
        d.addRow("اسم القاضي", judge);
        d.setValidator(() -> caseBox.getSelectedItem() == null ? "اختر القضية" : null);
        if (!d.open()) return false;

        LegalCase c = (LegalCase) caseBox.getSelectedItem();
        s.setCaseId(c.getId());
        s.setCaseNumber(c.getCaseNumber());
        s.setSessionDate(UI.getDateTime(date));
        s.setCourtName(court.getText().trim());
        s.setHall(hall.getText().trim());
        s.setCircuit(circuit.getText().trim());
        s.setJudgeName(judge.getText().trim());
        return true;
    }

    /** تسجيل مخرجات الجلسة: تأجيل / استدعاء شهود / حكم + جدولة الجلسة القادمة تلقائياً */
    private void onDecision() {
        int i = selected();
        if (i < 0) return;
        CourtSession s = rows.get(i);
        FormDialog d = new FormDialog(this, "قرار الجلسة - " + s.getCaseNumber());
        JComboBox<Decision> dec = new JComboBox<>(new Decision[]{Decision.ADJOURNED, Decision.WITNESSES, Decision.JUDGMENT});
        JTextArea notes = new JTextArea(UI.nz(s.getDecisionNotes()), 3, 20);
        JCheckBox schedule = new JCheckBox("جدولة الجلسة القادمة تلقائياً", true);
        JSpinner next = UI.dateTimeSpinner(s.getSessionDate().plusDays(14));
        dec.addActionListener(e -> {
            boolean judgment = dec.getSelectedItem() == Decision.JUDGMENT;
            schedule.setEnabled(!judgment);
            next.setEnabled(!judgment);
        });
        d.addRow("القرار", dec);
        d.addRow("ملاحظات القرار", UI.area(notes));
        d.addRow("", schedule);
        d.addRow("موعد الجلسة القادمة", next);
        if (!d.open()) return;
        Decision decision = (Decision) dec.getSelectedItem();
        LocalDateTime nextDate = (schedule.isSelected() && decision != Decision.JUDGMENT) ? UI.getDateTime(next) : null;
        service.recordDecision(s, decision, notes.getText().trim(), nextDate);
        if (decision == Decision.JUDGMENT)
            UI.info(this, "تم تسجيل الحكم. آخر موعد للطعن: " + Fmt.d(s.getAppealDeadline()) + " (سيظهر في التنبيهات)");
        refresh();
    }
}
