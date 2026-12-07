package lfms.util;

import lfms.exception.ValidationException;

/** سياسة كلمات المرور: 8 أحرف على الأقل، وفيها حرف ورقم، ولا تساوي اسم المستخدم. */
public final class PasswordPolicy {
    /** الحد الأدنى لطول كلمة المرور */
    public static final int MIN_LENGTH = 8;

    private PasswordPolicy() { }

    /**
     * يتحقق من قوة كلمة المرور.
     *
     * @param password كلمة المرور المقترحة
     * @param username اسم المستخدم (لا يجوز أن تساويه)
     * @throws ValidationException إن كانت ضعيفة
     */
    public static void check(String password, String username) {
        if (password == null || password.length() < MIN_LENGTH)
            throw new ValidationException("كلمة المرور يجب ألا تقل عن " + MIN_LENGTH + " أحرف");
        boolean letter = false, digit = false;
        for (char ch : password.toCharArray()) {
            if (Character.isLetter(ch)) letter = true;
            if (Character.isDigit(ch)) digit = true;
        }
        if (!letter || !digit) throw new ValidationException("كلمة المرور يجب أن تحتوي حرفاً ورقماً على الأقل");
        if (username != null && password.equalsIgnoreCase(username))
            throw new ValidationException("كلمة المرور لا يجوز أن تساوي اسم المستخدم");
    }
}
