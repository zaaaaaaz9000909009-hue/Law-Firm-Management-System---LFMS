package lfms.service;

import java.util.List;
import lfms.dao.AuditDao;
import lfms.dao.ClientDao;
import lfms.model.Client;
import lfms.model.Permission;
import lfms.util.Validators;

/** منطق الموكلين: التحقق من المدخلات وفحص الصلاحية قبل الحفظ أو الحذف. */
public class ClientService {
    private final ClientDao dao = new ClientDao();

    /**
     * @param q نص البحث (اسم أو هاتف)
     * @return الموكلون المطابقون
     */
    public List<Client> search(String q) { return dao.search(q); }

    /**
     * @param c موكل جديد
     * @return رقمه
     * @throws lfms.exception.PermissionDeniedException إن لم تكن الصلاحية متاحة
     * @throws lfms.exception.ValidationException إن كانت البيانات ناقصة
     */
    public int create(Client c) {
        Guard.require(Permission.CLIENTS_EDIT);
        validate(c);
        int id = dao.insert(c);
        c.setId(id);
        AuditDao.log("إضافة موكل", c.getFullName());
        return id;
    }

    /**
     * @param c موكل موجود (برقم الإصدار الذي قُرئ به)
     * @throws lfms.exception.StaleDataException إن عدّله مستخدم آخر
     */
    public void update(Client c) {
        Guard.require(Permission.CLIENTS_EDIT);
        validate(c);
        dao.update(c);
        AuditDao.log("تعديل موكل", c.getFullName());
    }

    /**
     * @param c الموكل المراد حذفه (يفشل إن كانت له قضايا)
     */
    public void delete(Client c) {
        Guard.require(Permission.CLIENTS_DELETE);
        dao.delete(c.getId());
        AuditDao.log("حذف موكل", c.getFullName());
    }

    private void validate(Client c) {
        c.setFullName(Validators.required(c.getFullName(), "اسم الموكل"));
        Validators.emailIfPresent(c.getEmail());
    }
}
