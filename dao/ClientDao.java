package lfms.dao;

import java.util.List;
import lfms.model.Client;
import lfms.model.Enums.*;
import lfms.util.CryptoUtil;

/** الفئة ClientDao ضمن طبقة الوصول للبيانات (DAO). */
public class ClientDao extends BaseDao {
    private final RowMapper<Client> mapper = rs -> {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setFullName(rs.getString("full_name"));
        c.setType(ClientType.valueOf(rs.getString("client_type")));
        c.setCategory(ClientCategory.valueOf(rs.getString("category")));
        c.setNationalId(CryptoUtil.decrypt(rs.getString("national_id")));   // فك تشفير الحقل الحساس
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setNotes(rs.getString("notes"));
        c.setVersion(rs.getInt("version"));
        return c;
    };

    /**
     * يبحث عن.
     *
     * @param q نص البحث
     * @return نتيجة العملية
     */
    public List<Client> search(String q) {
        String l = "%" + q + "%";
        return list("SELECT * FROM clients WHERE full_name LIKE ? OR phone LIKE ? ORDER BY full_name", mapper, l, l);
    }

    /**
     * يضيف.
     *
     * @param c الكائن المطلوب
     * @return نتيجة العملية
     */
    public int insert(Client c) {
        return exec("INSERT INTO clients(full_name,client_type,category,national_id,phone,email,address,notes) VALUES(?,?,?,?,?,?,?,?)",
                c.getFullName(), c.getType(), c.getCategory(), CryptoUtil.encrypt(c.getNationalId()),
                c.getPhone(), c.getEmail(), c.getAddress(), c.getNotes());
    }

    /**
     * يعدّل بيانات الموكل بقفل متفائل.
     *
     * @param c الموكل (برقم الإصدار الذي قُرئ به)
     * @throws lfms.exception.StaleDataException إن عدّله مستخدم آخر أثناء ذلك
     */
    public void update(Client c) {
        execVersioned("UPDATE clients SET full_name=?,client_type=?,category=?,national_id=?,phone=?,email=?,address=?,notes=?,version=version+1 WHERE id=? AND version=?",
                c.getFullName(), c.getType(), c.getCategory(), CryptoUtil.encrypt(c.getNationalId()),
                c.getPhone(), c.getEmail(), c.getAddress(), c.getNotes(), c.getId(), c.getVersion());
        c.setVersion(c.getVersion() + 1);
    }

    /** @return قائمة كل الموكلين (لاختيار الموكل المرتبط بحساب بوابة الموكل) */
    public List<Client> all() { return search(""); }

    /**
     * يحذف.
     *
     * @param id رقم السجل
     */
    public void delete(int id) { exec("DELETE FROM clients WHERE id=?", id); }
}
