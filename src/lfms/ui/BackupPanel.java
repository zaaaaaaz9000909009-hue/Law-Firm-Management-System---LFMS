package lfms.ui;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import lfms.service.BackupService;
import lfms.util.AppConfig;
import lfms.util.Fmt;

/** النسخ الاحتياطي والاستعادة (للمدير). */
public class BackupPanel extends AbstractCrudPanel {
    private final BackupService service = new BackupService();
    private List<File> rows = new ArrayList<>();

    /**
     * ينشئ كائن BackupPanel.
     */
    public BackupPanel() {
        super(false, "اسم الملف", "تاريخ النسخة", "الحجم");
        setHeading("النسخ الاحتياطي والاستعادة", "مكان النسخ: " + BackupService.dir().getAbsolutePath() + "   |   " + AppConfig.connectionLabel());
        addAction("نسخة احتياطية الآن", this::onBackup);
        addAction("استعادة النسخة المحددة", this::onRestoreSelected);
        addAction("استعادة من ملف آخر", this::onRestoreFile);
        addAction("فتح مجلد النسخ", this::onOpenFolder);
    }

    @Override
    protected void reload(String q) {
        rows = BackupService.list();
        model.setRowCount(0);
        for (File f : rows) model.addRow(new Object[]{f.getName(), Fmt.dt(java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(f.lastModified()), java.time.ZoneId.systemDefault())), Fmt.size(f.length())});
    }

    private void onBackup() {
        try {
            File f = service.backupNow();
            UI.success(this, "تم إنشاء النسخة الاحتياطية:\n" + f.getName());
            refresh();
        } catch (IOException | SQLException e) { UI.error(this, "تعذر إنشاء النسخة: " + e.getMessage()); }
    }

    private void onRestoreSelected() {
        int i = selected();
        if (i >= 0) restore(rows.get(i));
    }

    private void onRestoreFile() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("اختر ملف النسخة الاحتياطية");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) restore(fc.getSelectedFile());
    }

    private void restore(File f) {
        if (!UI.confirm(this, "ستُستبدل كل بيانات المنظومة الحالية بمحتوى النسخة:\n" + f.getName()
                + "\n\n(تؤخذ نسخة أمان من الوضع الحالي قبل الاستعادة). هل تريد المتابعة؟")) return;
        try {
            service.restore(f);
            UI.success(this, "تمت الاستعادة بنجاح.\nأغلق البرنامج وأعد تشغيله ليُحمَّل المحتوى المستعاد.");
            refresh();
        } catch (IOException | SQLException e) { UI.error(this, "تعذرت الاستعادة: " + e.getMessage()); }
    }

    private void onOpenFolder() {
        try { Desktop.getDesktop().open(BackupService.dir()); }
        catch (IOException | UnsupportedOperationException e) { UI.error(this, "تعذر فتح المجلد: " + BackupService.dir()); }
    }
}
