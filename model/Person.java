package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** الفئة الأم المجردة (Abstract) لكل شخص في النظام: المستخدم والموكل يرثان منها (Inheritance). */
public abstract class Person {
    private int id;
    private String fullName;
    private String phone;
    private String email;

    /**
     * يعيد id.
     *
     * @return قيمة id
     */
    public int getId() { return id; }
    /**
     * يضبط id.
     *
     * @param id رقم السجل
     */
    public void setId(int id) { this.id = id; }
    /**
     * يعيد full name.
     *
     * @return قيمة full name
     */
    public String getFullName() { return fullName; }
    /**
     * يضبط full name.
     *
     * @param fullName قيمة fullName
     */
    public void setFullName(String fullName) { this.fullName = fullName; }
    /**
     * يعيد phone.
     *
     * @return قيمة phone
     */
    public String getPhone() { return phone; }
    /**
     * يضبط phone.
     *
     * @param phone قيمة phone
     */
    public void setPhone(String phone) { this.phone = phone; }
    /**
     * يعيد email.
     *
     * @return قيمة email
     */
    public String getEmail() { return email; }
    /**
     * يضبط email.
     *
     * @param email قيمة email
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * دالة مجردة: كل فئة ابنة تنفذها بطريقتها (Polymorphism)
     *
     * @return قيمة display info
     */
    public abstract String getDisplayInfo();

    @Override public String toString() { return fullName; }
}
