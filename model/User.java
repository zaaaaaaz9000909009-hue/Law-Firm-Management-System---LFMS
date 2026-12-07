package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** مستخدم النظام (مدير / محامٍ مساعد / سكرتارية / موكل). */
public class User extends Person {
    private String username;
    private Role role;
    private boolean active = true;

    /**
     * يعيد username.
     *
     * @return قيمة username
     */
    public String getUsername() { return username; }
    /**
     * يضبط username.
     *
     * @param username اسم المستخدم
     */
    public void setUsername(String username) { this.username = username; }
    /**
     * يعيد role.
     *
     * @return قيمة role
     */
    public Role getRole() { return role; }
    /**
     * يضبط role.
     *
     * @param role دور المستخدم
     */
    public void setRole(Role role) { this.role = role; }
    /**
     * يتحقق مما إذا كان active.
     *
     * @return true إن تحقق الشرط
     */
    public boolean isActive() { return active; }
    /**
     * يضبط active.
     *
     * @param active قيمة active
     */
    public void setActive(boolean active) { this.active = active; }

    @Override public String getDisplayInfo() { return getFullName() + " (" + role + ")"; }
}
