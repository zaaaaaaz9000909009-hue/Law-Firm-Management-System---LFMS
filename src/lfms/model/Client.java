package lfms.model;

import lfms.model.Enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** الموكل: فرد أو شركة، دائم أو مؤقت. */
public class Client extends Person {
    private ClientType type;
    private ClientCategory category;
    private String nationalId;
    private String address;
    private String notes;

    /**
     * يعيد type.
     *
     * @return قيمة type
     */
    public ClientType getType() { return type; }
    /**
     * يضبط type.
     *
     * @param type النوع
     */
    public void setType(ClientType type) { this.type = type; }
    /**
     * يعيد category.
     *
     * @return قيمة category
     */
    public ClientCategory getCategory() { return category; }
    /**
     * يضبط category.
     *
     * @param category قيمة category
     */
    public void setCategory(ClientCategory category) { this.category = category; }
    /**
     * يعيد national id.
     *
     * @return قيمة national id
     */
    public String getNationalId() { return nationalId; }
    /**
     * يضبط national id.
     *
     * @param nationalId قيمة nationalId
     */
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    /**
     * يعيد address.
     *
     * @return قيمة address
     */
    public String getAddress() { return address; }
    /**
     * يضبط address.
     *
     * @param address قيمة address
     */
    public void setAddress(String address) { this.address = address; }
    /**
     * يعيد notes.
     *
     * @return قيمة notes
     */
    public String getNotes() { return notes; }
    /**
     * يضبط notes.
     *
     * @param notes الملاحظات
     */
    public void setNotes(String notes) { this.notes = notes; }

    @Override public String getDisplayInfo() { return getFullName() + " - " + type + " / " + category; }

    /** رقم إصدار السجل للقفل المتفائل: يزيد مع كل تعديل ويكشف التعديل المتزامن من مستخدم آخر */
    private int version;

    /**
     * يعيد version.
     *
     * @return قيمة version
     */
    public int getVersion() { return version; }
    /**
     * يضبط version.
     *
     * @param version قيمة version
     */
    public void setVersion(int version) { this.version = version; }
}
