package lfms.ui;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lfms.dao.CaseDao;
import lfms.exception.LfmsException;
import lfms.dao.DocumentDao;
import lfms.model.LegalCase;
import lfms.model.LegalDocument;
import lfms.service.DocumentService;
import lfms.util.Fmt;

/** الوحدة الثالثة: الأرشفة الرقمية (من الكمبيوتر أو السكانر) وإدارة الإصدارات (Version Control). */
public class DocumentsPanel extends AbstractCrudPanel {
    private final DocumentDao dao = new DocumentDao();
    private final CaseDao caseDao = new CaseDao();
    private final DocumentService service = new DocumentService();
    private final JComboBox<LegalCase> caseBox = new JComboBox<>();
    private boolean loading = false;
    private List<LegalDocument> rows = new ArrayList<>();

    /**
     * ينشئ كائن DocumentsPanel.
     */
    public DocumentsPanel() {
        super(false, "العنوان", "النوع", "الإصدار", "المصدر", "الحجم", "رُفع بواسطة", "تاريخ الرفع");
        setHeading("المستندات", "الأرشيف الرقمي للمذكرات والأدلة والأحكام: إرفاق من الكمبيوتر أو من السكانر مع تتبع الإصدارات");
        north.add(new JLabel("القضية:"));
        caseBox.setPreferredSize(new Dimension(420, 38));
        caseBox.addActionListener(e -> { if (!loading) refresh(); });
        north.add(caseBox);
        if (user.getRole().canUploadDocuments()) {
            addAction("رفع من الكمبيوتر", () -> uploadNew(DocumentActions.FROM_FILE));
            addAction("مسح من السكانر", () -> uploadNew(DocumentActions.FROM_SCANNER));
            addAction("إصدار جديد", this::onNewVersion);
        }
        addAction("فتح", this::onOpen);
        addAction("حفظ نسخة", this::onSaveCopy);
        addAction("سجل الإصدارات", this::onHistory);
    }

    @Override
    protected void reload(String q) {
        loading = true;
        LegalCase prev = (LegalCase) caseBox.getSelectedItem();
        caseBox.removeAllItems();
        for (LegalCase c : caseDao.search("", user)) {
            caseBox.addItem(c);
            if (prev != null && prev.getId() == c.getId()) caseBox.setSelectedItem(c);
        }
        loading = false;
        LegalCase c = (LegalCase) caseBox.getSelectedItem();
        rows = c == null ? new ArrayList<LegalDocument>() : dao.latestByCase(c.getId());
        model.setRowCount(0);
        for (LegalDocument d : rows)
            model.addRow(new Object[]{d.getTitle(), d.getDocType(), d.getVersionNo(), sourceLabel(d.getSource()),
                    Fmt.size(d.getSizeBytes()), d.getUploadedBy(), Fmt.dt(d.getUploadedAt())});
    }

    private static String sourceLabel(String s) { return DocumentService.SOURCE_SCANNER.equals(s) ? "سكانر" : "ملف"; }

    private void uploadNew(int source) {
        LegalCase c = (LegalCase) caseBox.getSelectedItem();
        if (c == null) { UI.error(this, "اختر قضية أولاً"); return; }
        DocumentActions.uploadNew(this, c.getId(), c.getCaseNumber(), source, this::refresh);
    }

    private void onNewVersion() {
        int i = selected();
        if (i < 0) return;
        LegalDocument old = rows.get(i);
        int source = DocumentActions.chooseSource(this);
        if (source < 0) return;
        DocumentActions.obtainFile(this, source, (file, src) -> {
            FormDialog d = new FormDialog(this, "إصدار جديد من: " + old.getTitle());
            JTextField note = new JTextField();
            d.addRow("وصف التعديل", note);
            d.setValidator(() -> note.getText().trim().isEmpty() ? "اكتب وصفاً للتعديل" : null);
            if (!d.open()) return;
            try {
                service.upload(old.getCaseId(), file, old.getTitle(), old.getDocType(), src, old.getDocGroup(), note.getText().trim());
                refresh();
            } catch (IOException | LfmsException e) { UI.error(this, "تعذر الإرفاق: " + e.getMessage()); }
        });
    }

    private void onOpen() {
        int i = selected();
        if (i >= 0) DocumentActions.open(this, rows.get(i));
    }

    private void onSaveCopy() {
        int i = selected();
        if (i >= 0) DocumentActions.saveCopy(this, rows.get(i));
    }

    /** عرض كل إصدارات المستند المحدد */
    private void onHistory() {
        int i = selected();
        if (i < 0) return;
        List<LegalDocument> h = dao.history(rows.get(i).getDocGroup());
        DefaultTableModel m = UI.model("الإصدار", "التاريخ", "بواسطة", "وصف التعديل", "الملف");
        for (LegalDocument d : h) m.addRow(new Object[]{d.getVersionNo(), Fmt.dt(d.getUploadedAt()), d.getUploadedBy(), d.getChangeNote(), d.getOriginalName()});
        JTable t = UI.table(m);
        JButton open = new JButton("فتح الإصدار المحدد");
        open.putClientProperty("style", "primary");
        JDialog dlg = new JDialog(UI.window(this), "سجل إصدارات: " + rows.get(i).getTitle(), Dialog.ModalityType.APPLICATION_MODAL);
        open.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r >= 0) DocumentActions.open(dlg, h.get(t.convertRowIndexToModel(r)));
        });
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 8));
        p.add(open);
        dlg.getContentPane().add(UI.scroll(t), BorderLayout.CENTER);
        dlg.getContentPane().add(p, BorderLayout.SOUTH);
        dlg.setSize(740, 340);
        dlg.setLocationRelativeTo(this);
        dlg.applyComponentOrientation(UI.RTL);
        dlg.setVisible(true);
    }
}
