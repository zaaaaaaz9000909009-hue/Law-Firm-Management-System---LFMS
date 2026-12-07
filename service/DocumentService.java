package lfms.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.UUID;
import lfms.dao.AuditDao;
import lfms.dao.DocumentDao;
import lfms.model.Enums.DocType;
import lfms.model.LegalDocument;
import lfms.model.User;
import lfms.util.AppConfig;
import lfms.util.AppSession;

/** الأرشفة الرقمية: حفظ الملف داخل قاعدة البيانات مع رقم إصدار، وفتحه أو حفظ نسخة منه لاحقاً. */
public class DocumentService {
    public static final String SOURCE_FILE = "FILE", SOURCE_SCANNER = "SCANNER";
    private final DocumentDao dao = new DocumentDao();

    /**
     * group = null => مستند جديد؛ غير ذلك => إصدار جديد من مستند موجود
     *
     * @param caseId رقم القضية
     * @param src الملف المصدر
     * @param title العنوان
     * @param type النوع
     * @param source مصدر المستند
     * @param group مجموعة المستند
     * @param changeNote ملاحظة التغيير
     * @return نتيجة العملية
     */
    public LegalDocument upload(int caseId, File src, String title, DocType type, String source,
                                String group, String changeNote) throws IOException {
        Guard.require(lfms.model.Permission.DOCUMENTS_UPLOAD);
        long max = AppConfig.MAX_FILE_MB * 1024L * 1024L;
        if (src.length() > max) throw new IOException("حجم الملف أكبر من الحد المسموح (" + AppConfig.MAX_FILE_MB + " ميجابايت)");
        byte[] data = Files.readAllBytes(src.toPath());

        User u = AppSession.getUser();
        LegalDocument d = new LegalDocument();
        d.setCaseId(caseId);
        d.setDocGroup(group == null ? UUID.randomUUID().toString() : group);
        d.setVersionNo(dao.maxVersion(d.getDocGroup()) + 1);
        d.setTitle(title);
        d.setDocType(type);
        d.setOriginalName(src.getName());
        d.setSource(source);
        d.setUploadedBy(u.getFullName());
        d.setUploadedAt(LocalDateTime.now());
        d.setChangeNote(changeNote);
        dao.insert(d, data);
        AuditDao.log("إرفاق مستند", title + " (إصدار " + d.getVersionNo() + ", " + source + ")");
        return d;
    }

    /**
     * ينسخ محتوى المستند إلى ملف مؤقت (لفتحه ببرنامج الجهاز)
     *
     * @param d التاريخ أو الكائن
     * @return نتيجة العملية
     */
    public File toTempFile(LegalDocument d) throws IOException {
        String name = d.getOriginalName() == null ? "document" : d.getOriginalName();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')) : "";
        File f = File.createTempFile("lfms_doc_", ext);
        f.deleteOnExit();
        writeTo(d, f);
        return f;
    }

    /**
     * حفظ نسخة من المستند في مكان يختاره المستخدم
     *
     * @param d التاريخ أو الكائن
     * @param target الملف الهدف
     */
    public void writeTo(LegalDocument d, File target) throws IOException {
        byte[] data = dao.content(d.getId());
        if (data != null) { Files.write(target.toPath(), data); return; }
        // مستند قديم محفوظ كملف على القرص (قبل التخزين داخل القاعدة)
        File old = new File(d.getFilePath() == null ? "" : d.getFilePath());
        if (old.exists()) { Files.copy(old.toPath(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); return; }
        throw new IOException("محتوى المستند غير موجود");
    }
}
