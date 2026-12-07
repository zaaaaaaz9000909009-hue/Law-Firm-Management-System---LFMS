package lfms.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import lfms.exception.ValidationException;
import lfms.model.Role;
import lfms.model.User;
import lfms.service.UserService;
import lfms.util.PasswordPolicy;

/** إدارة المستخدمين والأدوار وإعادة تعيين كلمات المرور (للمدير فقط). */
public class UsersPanel extends AbstractCrudPanel {
    private final UserService service = new UserService();
    private List<User> rows = new ArrayList<>();

    /**
     * ينشئ كائن UsersPanel.
     */
    public UsersPanel() {
        super(false, "اسم المستخدم", "الاسم الكامل", "الدور", "الهاتف", "الحالة");
        setHeading("المستخدمون", "إدارة حسابات الموظفين وأدوارهم وكلمات مرورهم");
        addAction("إضافة مستخدم", this::onAdd);
        addAction("تعديل / إعادة تعيين كلمة المرور", this::onEdit);
    }

    @Override
    protected void reload(String q) {
        rows = service.findAll();
        model.setRowCount(0);
        for (User u : rows)
            model.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole(), u.getPhone(), u.isActive() ? "مفعّل" : "معطّل"});
    }

    private void onAdd() {
        User u = new User();
        u.setRole(Role.ASSOCIATE);
        if (showForm(u, true)) refresh();
    }

    private void onEdit() {
        int i = selected();
        if (i < 0) return;
        if (showForm(rows.get(i), false)) refresh();
    }

    private boolean showForm(User u, boolean isNew) {
        FormDialog d = new FormDialog(this, isNew ? "مستخدم جديد" : "تعديل المستخدم");
        JTextField username = new JTextField(u.getUsername());
        username.setEnabled(isNew);
        JTextField name = new JTextField(u.getFullName());
        JTextField phone = new JTextField(u.getPhone());
        JTextField email = new JTextField(u.getEmail());
        JComboBox<Role> role = new JComboBox<>(Role.values());
        role.setSelectedItem(u.getRole());
        PasswordInput pass = new PasswordInput();
        JCheckBox active = new JCheckBox("الحساب مفعّل", u.isActive());

        d.addRow("اسم المستخدم *", username);
        d.addRow("الاسم الكامل *", name);
        d.addRow("الدور", role);
        d.addRow("الهاتف", phone);
        d.addRow("البريد", email);
        d.addRow(isNew ? "كلمة المرور المؤقتة *" : "كلمة مرور جديدة (اتركها فارغة للإبقاء)", pass);
        d.addRow("", active);
        d.setValidator(() -> {
            if (username.getText().trim().isEmpty() || name.getText().trim().isEmpty()) return "اسم المستخدم والاسم الكامل مطلوبان";
            String pw = new String(pass.getPassword());
            if (isNew || !pw.isEmpty()) {
                try { PasswordPolicy.check(pw, username.getText().trim()); }
                catch (ValidationException e) { return e.getMessage(); }
            }
            return null;
        });
        if (!d.open()) return false;

        u.setUsername(username.getText().trim());
        u.setFullName(name.getText().trim());
        u.setPhone(phone.getText().trim());
        u.setEmail(email.getText().trim());
        u.setRole((Role) role.getSelectedItem());
        u.setActive(active.isSelected());
        service.save(u, new String(pass.getPassword()), isNew);
        return true;
    }
}
