package lfms.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import lfms.dao.AuditDao;
import lfms.dao.ClientDao;
import lfms.model.Client;
import lfms.model.Enums.*;

/** الوحدة الأولى (أ): تسجيل الموكلين وتصنيفهم. */
public class ClientsPanel extends AbstractCrudPanel {
    private final ClientDao dao = new ClientDao();
    private final lfms.service.ClientService service = new lfms.service.ClientService();
    private List<Client> rows = new ArrayList<>();

    /**
     * ينشئ كائن ClientsPanel.
     */
    public ClientsPanel() {
        super(true, "الاسم", "النوع", "التصنيف", "الهاتف", "البريد الإلكتروني", "العنوان");
        setHeading("الموكلون", "سجل الموكلين وتصنيفهم (أفراد / شركات، دائم / مؤقت)");
        if (user.getRole().canRegisterClients()) {
            addAction("إضافة موكل", this::onAdd);
            addAction("تعديل", this::onEdit);
        }
        if (user.getRole().canDeleteClients()) addAction("حذف", this::onDelete);
    }

    @Override
    protected void reload(String q) {
        rows = dao.search(q);
        model.setRowCount(0);
        for (Client c : rows)
            model.addRow(new Object[]{c.getFullName(), c.getType(), c.getCategory(), c.getPhone(), c.getEmail(), c.getAddress()});
    }

    private void onAdd() {
        Client c = new Client();
        c.setType(ClientType.INDIVIDUAL);
        c.setCategory(ClientCategory.TEMPORARY);
        if (showForm(c)) {
            service.create(c);
            refresh();
        }
    }

    private void onEdit() {
        int i = selected();
        if (i < 0) return;
        Client c = rows.get(i);
        if (showForm(c)) {
            service.update(c);
            refresh();
        }
    }

    private void onDelete() {
        int i = selected();
        if (i < 0) return;
        Client c = rows.get(i);
        if (UI.confirm(this, "هل تريد حذف الموكل: " + c.getFullName() + "؟")) {
            service.delete(c);
            refresh();
        }
    }

    private boolean showForm(Client c) {
        FormDialog d = new FormDialog(this, c.getId() == 0 ? "إضافة موكل" : "تعديل بيانات الموكل");
        JTextField name = new JTextField(c.getFullName());
        JTextField nid = new JTextField(c.getNationalId());
        JTextField phone = new JTextField(c.getPhone());
        JTextField email = new JTextField(c.getEmail());
        JTextField address = new JTextField(c.getAddress());
        JTextField notes = new JTextField(c.getNotes());
        JComboBox<ClientType> type = new JComboBox<>(ClientType.values());
        type.setSelectedItem(c.getType());
        JComboBox<ClientCategory> cat = new JComboBox<>(ClientCategory.values());
        cat.setSelectedItem(c.getCategory());
        d.addRow("الاسم الكامل *", name);
        d.addRow("نوع الموكل", type);
        d.addRow("التصنيف", cat);
        d.addRow("الرقم الوطني (مشفّر)", nid);
        d.addRow("الهاتف", phone);
        d.addRow("البريد الإلكتروني", email);
        d.addRow("العنوان", address);
        d.addRow("ملاحظات", notes);
        d.setValidator(() -> name.getText().trim().isEmpty() ? "اسم الموكل مطلوب" : null);
        if (!d.open()) return false;
        c.setFullName(name.getText().trim());
        c.setType((ClientType) type.getSelectedItem());
        c.setCategory((ClientCategory) cat.getSelectedItem());
        c.setNationalId(nid.getText().trim());
        c.setPhone(phone.getText().trim());
        c.setEmail(email.getText().trim());
        c.setAddress(address.getText().trim());
        c.setNotes(notes.getText().trim());
        return true;
    }
}
