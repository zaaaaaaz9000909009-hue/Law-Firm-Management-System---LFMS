package lfms.ui;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.*;
import lfms.exception.LfmsException;
import lfms.model.Enums.DocType;
import lfms.model.LegalCase;
import lfms.model.LegalDocument;
import lfms.service.DocumentService;
import lfms.service.ScannerService;
import lfms.util.Fmt;

/** عمليات إرفاق المستندات المشتركة بين صفحة القضايا وصفحة المستندات: من الكمبيوتر أو من السكانر. */
final class DocumentActions {
    static final int FROM_FILE = 0, FROM_SCANNER = 1;
    private static final DocumentService SERVICE = new DocumentService();

    private DocumentActions() { }

    /** يسأل المستخدم عن مصدر المستند: 0 = ملف، 1 = سكانر، -1 = إلغاء */
    static int chooseSource(Component parent) {
        int i = Dialogs.show(parent, Dialogs.Kind.QUESTION, "إرفاق مستند", "من أين تريد إرفاق المستند؟", "من الكمبيوتر", "من السكانر", "إلغاء");
        return (i == 0 || i == 1) ? i : -1;
    }

    /** يحصل على ملف من المصدر المختار ثم يستدعي cb(الملف، المصدر) */
    static void obtainFile(Component parent, int source, BiConsumer<File, String> cb) {
        if (source == FROM_FILE) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("اختر المستند");
            if (fc.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) cb.accept(fc.getSelectedFile(), DocumentService.SOURCE_FILE);
        } else {
            scan(parent, f -> cb.accept(f, DocumentService.SOURCE_SCANNER));
        }
    }

    /** تشغيل السكانر في خيط خلفي مع نافذة انتظار (حتى لا تتجمد الواجهة) */
    static void scan(Component parent, Consumer<File> onFile) {
        JDialog wait = new JDialog(UI.window(parent), "المسح الضوئي", Dialog.ModalityType.APPLICATION_MODAL);
        wait.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JLabel l = new JLabel("<html><body dir='rtl' style='width:280px'>جارٍ تشغيل السكانر ...<br>أكمل المسح من نافذة السكانر، وسيُغلق هذا الإطار تلقائياً عند الانتهاء.</body></html>");
        l.setFont(Theme.FONT);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        p.add(l, BorderLayout.CENTER);
        p.add(bar, BorderLayout.SOUTH);
        wait.setContentPane(p);
        wait.pack();
        wait.setLocationRelativeTo(UI.window(parent));
        wait.applyComponentOrientation(UI.RTL);

        SwingWorker<File, Void> w = new SwingWorker<File, Void>() {
            @Override protected File doInBackground() throws Exception { return ScannerService.scan(); }
            @Override protected void done() {
                wait.dispose();
                try {
                    File f = get();
                    if (f != null) onFile.accept(f);
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable t = e.getCause();
                    if (t instanceof ScannerService.NotConfiguredException) askNetworkScanner(parent, t.getMessage(), onFile);
                    else UI.error(parent, t == null ? e.toString() : t.getMessage());
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        };
        w.execute();
        wait.setVisible(true);
    }

    /**
     * لا توجد طريقة مسح مباشرة على هذا الجهاز (مثل ماك بلا SANE): نطلب عنوان سكانر/طابعة شبكة تدعم AirScan،
     * نحفظه في الإعدادات ثم نعيد المسح.
     */
    private static void askNetworkScanner(Component parent, String explanation, Consumer<File> onFile) {
        String host = JOptionPane.showInputDialog(UI.window(parent),
                explanation + "\n\nعنوان IP للسكانر على الشبكة (مثال 192.168.1.50):", "إعداد سكانر الشبكة", JOptionPane.QUESTION_MESSAGE);
        if (host == null || host.trim().isEmpty()) return;
        ScannerService.setEsclHost(host.trim());
        scan(parent, onFile);
    }

    /** رفع مستند جديد لقضية (عنوان + نوع) */
    static void uploadNew(Component parent, int caseId, String caseNumber, int source, Runnable after) {
        obtainFile(parent, source, (file, src) -> {
            FormDialog d = new FormDialog(parent, "إرفاق مستند - " + caseNumber);
            JTextField title = new JTextField(DocumentService.SOURCE_SCANNER.equals(src)
                    ? "مسح ضوئي " + Fmt.dt(java.time.LocalDateTime.now()) : file.getName());
            JComboBox<DocType> type = new JComboBox<>(DocType.values());
            d.addRow("عنوان المستند", title);
            d.addRow("نوع المستند", type);
            d.addRow("الملف", new JLabel(file.getName() + "  (" + Fmt.size(file.length()) + ")"));
            d.setValidator(() -> title.getText().trim().isEmpty() ? "العنوان مطلوب" : null);
            if (!d.open()) return;
            try {
                SERVICE.upload(caseId, file, title.getText().trim(), (DocType) type.getSelectedItem(), src, null, "الإصدار الأول");
                UI.success(parent, "تم إرفاق المستند وحفظه في القاعدة");
                if (after != null) after.run();
            } catch (IOException | LfmsException e) { UI.error(parent, "تعذر الإرفاق: " + e.getMessage()); }
        });
    }

    /** إرفاق مستند من صفحة القضايا: اختيار المصدر ثم الرفع */
    static void attachToCase(Component parent, LegalCase c, Runnable after) {
        int s = chooseSource(parent);
        if (s >= 0) uploadNew(parent, c.getId(), c.getCaseNumber(), s, after);
    }

    /** فتح المستند ببرنامج الجهاز (يُكتب في ملف مؤقت) */
    static void open(Component parent, LegalDocument d) {
        try {
            File f = SERVICE.toTempFile(d);
            Desktop.getDesktop().open(f);
        } catch (IOException | UnsupportedOperationException | LfmsException e) { UI.error(parent, "تعذر فتح المستند: " + e.getMessage()); }
    }

    /** حفظ نسخة من المستند في مكان يختاره المستخدم */
    static void saveCopy(Component parent, LegalDocument d) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(d.getOriginalName() == null ? "document" : d.getOriginalName()));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File t = fc.getSelectedFile();
        if (t.exists() && !UI.confirm(parent, "الملف موجود. هل تريد استبداله؟")) return;
        try {
            SERVICE.writeTo(d, t);
            UI.success(parent, "تم حفظ النسخة");
        } catch (IOException | LfmsException e) { UI.error(parent, "تعذر الحفظ: " + e.getMessage()); }
    }
}
