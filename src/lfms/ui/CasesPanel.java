package lfms.ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import lfms.dao.*;
import lfms.model.*;
import lfms.model.Enums.*;

/** الوحدة الأولى (ب): ملفات القضايا، درجات التقاضي، الفريق القانوني، وتسجيل الساعات. */
public class CasesPanel extends AbstractCrudPanel {
    private final CaseDao dao = new CaseDao();
    private final lfms.service.CaseService service = new lfms.service.CaseService();
    private final ClientDao clientDao = new ClientDao();
    private final UserDao userDao = new UserDao();
    private final BillingDao billingDao = new BillingDao();
    private List<LegalCase> rows = new ArrayList<>();

    /**
     * ينشئ كائن CasesPanel.
     */
    public CasesPanel() {
        super(true, "رقم القضية", "العنوان", "الموكل", "النوع", "الدرجة", "الحالة", "المحامي المسؤول", "المحكمة");
        setHeading("القضايا", "ملفات القضايا ودرجات التقاضي والفريق القانوني المسؤول");
        Role r = user.getRole();
        if (r.canCreateCases()) addAction("قضية جديدة", this::onAdd);
        if (r.canEditCases() || r.canProgressCases()) addAction("تعديل", this::onEdit);
        if (r.canAssignLawyers()) addAction("تعيين الفريق القانوني", this::onTeam);
        if (r.canLogTime()) addAction("تسجيل ساعات عمل", this::onTime);
        if (r.canUploadDocuments()) addAction("إرفاق مستند", this::onAttach);
        if (r.canDeleteCases()) addAction("حذف", this::onDelete);
    }

    @Override
    protected void reload(String q) {
        rows = dao.search(q, user);
        model.setRowCount(0);
        for (LegalCase c : rows)
            model.addRow(new Object[]{c.getCaseNumber(), c.getTitle(), c.getClientName(), c.getCaseType(), c.getStage(),
                    c.getStatus(), UI.nz(c.getLawyerName()), c.getCourtName()});
    }

    private void onAdd() {
        LegalCase c = new LegalCase();
        c.setCaseType(CaseType.CIVIL);
        c.setStage(Stage.PRIMARY);
        c.setStatus(CaseStatus.OPEN);
        c.setFeeType(FeeType.FIXED);
        c.setOpenedDate(LocalDate.now());
        if (showForm(c)) {
            service.create(c);
            UI.info(this, "تم فتح القضية برقم: " + c.getCaseNumber());
            refresh();
        }
    }

    private void onEdit() {
        int i = selected();
        if (i < 0) return;
        LegalCase c = rows.get(i);
        if (showForm(c)) {
            if (user.getRole().canEditCases()) service.update(c); else service.updateProgress(c);
            refresh();
        }
    }

    private void onDelete() {
        int i = selected();
        if (i < 0) return;
        LegalCase c = rows.get(i);
        if (UI.confirm(this, "سيتم حذف القضية وكل جلساتها ومستنداتها. هل أنت متأكد؟")) {
            service.delete(c);
            refresh();
        }
    }

    /** تعيين الفريق القانوني المسؤول عن القضية */
    private void onTeam() {
        int i = selected();
        if (i < 0) return;
        LegalCase c = rows.get(i);
        List<User> staff = userDao.findStaff();
        List<Integer> current = dao.teamIds(c.getId());
        JList<User> list = new JList<>(staff.toArray(new User[0]));
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        List<Integer> idx = new ArrayList<>();
        for (int k = 0; k < staff.size(); k++) if (current.contains(staff.get(k).getId())) idx.add(k);
        int[] sel = new int[idx.size()];
        for (int k = 0; k < sel.length; k++) sel[k] = idx.get(k);
        list.setSelectedIndices(sel);

        FormDialog d = new FormDialog(this, "الفريق القانوني - " + c.getCaseNumber());
        JScrollPane sp = new JScrollPane(list);
        sp.setPreferredSize(new java.awt.Dimension(300, 140));
        d.addRow("اختر الأعضاء (Ctrl للتعدد)", sp);
        if (!d.open()) return;
        List<Integer> ids = new ArrayList<>();
        for (User u : list.getSelectedValuesList()) ids.add(u.getId());
        service.setTeam(c.getId(), ids);
        AuditDao.log("تعيين فريق قضية", c.getCaseNumber());
        UI.info(this, "تم حفظ الفريق القانوني");
    }

    /** إرفاق مستند بالقضية المحددة (من الكمبيوتر أو السكانر) */
    private void onAttach() {
        int i = selected();
        if (i < 0) return;
        DocumentActions.attachToCase(this, rows.get(i), null);
    }

    /** تسجيل ساعات عمل على القضية (للأتعاب بالساعات) */
    private void onTime() {
        int i = selected();
        if (i < 0) return;
        LegalCase c = rows.get(i);
        FormDialog d = new FormDialog(this, "تسجيل ساعات عمل");
        JTextField hours = new JTextField("1");
        JSpinner date = UI.dateSpinner(LocalDate.now());
        JTextField desc = new JTextField();
        d.addRow("القضية", new JLabel(c.toString()));
        d.addRow("عدد الساعات", hours);
        d.addRow("التاريخ", date);
        d.addRow("وصف العمل", desc);
        d.setValidator(() -> {
            java.math.BigDecimal h = UI.parseMoney(hours.getText());
            return (h == null || h.signum() <= 0) ? "عدد الساعات غير صحيح" : null;
        });
        if (!d.open()) return;
        TimeEntry t = new TimeEntry();
        t.setCaseId(c.getId());
        t.setUserId(user.getId());
        t.setWorkDate(UI.getDate(date));
        t.setHours(UI.parseMoney(hours.getText()));
        t.setDescription(desc.getText().trim());
        billingDao.addTime(t);
        UI.info(this, "تم التسجيل. إجمالي الساعات غير المفوترة على القضية: " + billingDao.unbilledHours(c.getId()));
    }

    private boolean showForm(LegalCase c) {
        Role r = user.getRole();
        boolean isNew = c.getId() == 0;
        boolean full = isNew ? r.canCreateCases() : r.canEditCases();       // الحقول الأساسية
        boolean progress = isNew || r.canProgressCases();                    // الدرجة والحالة والملاحظات
        FormDialog d = new FormDialog(this, c.getId() == 0 ? "قضية جديدة" : "تعديل القضية " + c.getCaseNumber());

        JTextField title = new JTextField(c.getTitle());
        JTextField court = new JTextField(c.getCourtName());
        JComboBox<CaseType> type = new JComboBox<>(CaseType.values());
        type.setSelectedItem(c.getCaseType());
        JComboBox<Stage> stage = new JComboBox<>(Stage.values());
        stage.setSelectedItem(c.getStage());
        JComboBox<CaseStatus> status = new JComboBox<>(CaseStatus.values());
        status.setSelectedItem(c.getStatus());

        List<Client> clients = clientDao.search("");
        JComboBox<Client> clientBox = new JComboBox<>(clients.toArray(new Client[0]));
        for (Client x : clients) if (x.getId() == c.getClientId()) clientBox.setSelectedItem(x);

        List<User> staff = new ArrayList<>();
        staff.add(null);
        staff.addAll(userDao.findStaff());
        JComboBox<User> lawyerBox = new JComboBox<>(staff.toArray(new User[0]));
        if (c.getLawyerId() != null)
            for (User x : staff) if (x != null && x.getId() == c.getLawyerId()) lawyerBox.setSelectedItem(x);

        JComboBox<FeeType> feeType = new JComboBox<>(FeeType.values());
        feeType.setSelectedItem(c.getFeeType());
        JTextField feeValue = new JTextField(c.getFeeValue().toPlainString());
        JTextField claim = new JTextField(c.getClaimAmount().toPlainString());
        JSpinner opened = UI.dateSpinner(c.getOpenedDate());
        JTextArea desc = new JTextArea(UI.nz(c.getDescription()), 3, 20);
        JTextArea notes = new JTextArea(UI.nz(c.getInternalNotes()), 3, 20);

        // صلاحيات الحقول: المحامي المساعد يعدّل الدرجة والحالة والملاحظات فقط
        for (JComponent x : new JComponent[]{title, court, type, clientBox, feeType, feeValue, claim, opened, desc}) x.setEnabled(full);
        lawyerBox.setEnabled(r.canAssignLawyers());
        stage.setEnabled(progress);
        status.setEnabled(progress);
        notes.setEnabled(progress);

        d.addRow("عنوان القضية *", title);
        d.addRow("الموكل *", clientBox);
        d.addRow("نوع القضية", type);
        d.addRow("درجة التقاضي", stage);
        d.addRow("حالة القضية", status);
        d.addRow("المحامي المسؤول", lawyerBox);
        d.addRow("المحكمة", court);
        d.addRow("تاريخ فتح الملف", opened);
        d.addRow("نوع الأتعاب", feeType);
        d.addRow("قيمة الأتعاب / النسبة / سعر الساعة", feeValue);
        d.addRow("قيمة المطالبة (للنسبة المئوية)", claim);
        d.addRow("وصف القضية", UI.area(desc));
        d.addRow("ملاحظات داخلية (مشفّرة)", UI.area(notes));
        d.setValidator(() -> {
            if (title.getText().trim().isEmpty()) return "عنوان القضية مطلوب";
            if (clientBox.getSelectedItem() == null) return "اختر الموكل (سجّل موكلاً أولاً)";
            if (UI.parseMoney(feeValue.getText()) == null || UI.parseMoney(claim.getText()) == null) return "قيمة الأتعاب أو المطالبة غير صحيحة";
            return null;
        });
        if (!d.open()) return false;

        c.setTitle(title.getText().trim());
        c.setCourtName(court.getText().trim());
        c.setCaseType((CaseType) type.getSelectedItem());
        c.setStage((Stage) stage.getSelectedItem());
        c.setStatus((CaseStatus) status.getSelectedItem());
        c.setClientId(((Client) clientBox.getSelectedItem()).getId());
        User lw = (User) lawyerBox.getSelectedItem();
        c.setLawyerId(lw == null ? null : lw.getId());
        c.setFeeType((FeeType) feeType.getSelectedItem());
        c.setFeeValue(UI.parseMoney(feeValue.getText()));
        c.setClaimAmount(UI.parseMoney(claim.getText()));
        c.setOpenedDate(UI.getDate(opened));
        c.setDescription(desc.getText().trim());
        c.setInternalNotes(notes.getText().trim());
        return true;
    }
}
