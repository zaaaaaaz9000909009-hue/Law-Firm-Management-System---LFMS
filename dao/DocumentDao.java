package lfms.dao;

import java.util.List;
import lfms.model.Enums.DocType;
import lfms.model.LegalDocument;

/** المستندات: محتوى الملف يُخزَّن في العمود content (BLOB) ولا يُجلب مع القوائم إلا عند الفتح. */
public class DocumentDao extends BaseDao {
    private static final String SEL = "SELECT d.id,d.case_id,d.doc_group,d.version_no,d.title,d.doc_type,d.file_path,d.original_name,"
            + "d.size_bytes,d.source,d.uploaded_by,d.uploaded_at,d.change_note,c.case_number "
            + "FROM documents d JOIN cases c ON c.id=d.case_id ";
    private static final String LATEST = " d.version_no=(SELECT MAX(x.version_no) FROM documents x WHERE x.doc_group=d.doc_group) ";

    private final RowMapper<LegalDocument> mapper = rs -> {
        LegalDocument d = new LegalDocument();
        d.setId(rs.getInt("id"));
        d.setCaseId(rs.getInt("case_id"));
        d.setCaseNumber(rs.getString("case_number"));
        d.setDocGroup(rs.getString("doc_group"));
        d.setVersionNo(rs.getInt("version_no"));
        d.setTitle(rs.getString("title"));
        d.setDocType(DocType.valueOf(rs.getString("doc_type")));
        d.setFilePath(rs.getString("file_path"));
        d.setOriginalName(rs.getString("original_name"));
        d.setSizeBytes(rs.getLong("size_bytes"));
        d.setSource(rs.getString("source"));
        d.setUploadedBy(rs.getString("uploaded_by"));
        d.setUploadedAt(dateTime(rs, "uploaded_at"));
        d.setChangeNote(rs.getString("change_note"));
        return d;
    };

    /**
     * آخر إصدار لكل مستند في القضية
     *
     * @param caseId رقم القضية
     * @return نتيجة العملية
     */
    public List<LegalDocument> latestByCase(int caseId) {
        return list(SEL + "WHERE d.case_id=? AND " + LATEST + "ORDER BY d.uploaded_at DESC", mapper, caseId);
    }

    /**
     * سجل كل إصدارات المستند (Version Control)
     *
     * @param docGroup قيمة docGroup
     * @return نتيجة العملية
     */
    public List<LegalDocument> history(String docGroup) {
        return list(SEL + "WHERE d.doc_group=? ORDER BY d.version_no DESC", mapper, docGroup);
    }

    /**
     * ينفّذ العملية: max version.
     *
     * @param docGroup قيمة docGroup
     * @return نتيجة العملية
     */
    public int maxVersion(String docGroup) {
        Integer v = one("SELECT COALESCE(MAX(version_no),0) FROM documents WHERE doc_group=?", rs -> rs.getInt(1), docGroup);
        return v == null ? 0 : v;
    }

    /**
     * يضيف.
     *
     * @param d التاريخ أو الكائن
     * @param content قيمة content
     * @return نتيجة العملية
     */
    public int insert(LegalDocument d, byte[] content) {
        return exec("INSERT INTO documents(case_id,doc_group,version_no,title,doc_type,file_path,original_name,size_bytes,source,content,uploaded_by,uploaded_at,change_note) "
                        + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",
                d.getCaseId(), d.getDocGroup(), d.getVersionNo(), d.getTitle(), d.getDocType(), "", d.getOriginalName(),
                content.length, d.getSource(), content, d.getUploadedBy(), d.getUploadedAt(), d.getChangeNote());
    }

    /**
     * محتوى الملف (null إن كان المستند قديماً محفوظاً على القرص)
     *
     * @param id رقم السجل
     * @return نتيجة العملية
     */
    public byte[] content(int id) {
        return one("SELECT content FROM documents WHERE id=?", rs -> rs.getBytes(1), id);
    }
}
