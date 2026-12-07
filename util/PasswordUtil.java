package lfms.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * تجزئة كلمات المرور بخوارزمية PBKDF2-HMAC-SHA256 (120,000 جولة) مع ملح عشوائي لكل مستخدم.
 * الصيغة المخزنة: {@code pbkdf2$<الجولات>$<التجزئة>}. ما زالت كلمات المرور القديمة (SHA-256 بجولة واحدة)
 * مقبولة عند الدخول ثم تُرقّى تلقائياً إلى الصيغة الجديدة. لا تُخزَّن كلمة المرور نفسها أبداً.
 */
public final class PasswordUtil {
    private static final String PREFIX = "pbkdf2$";
    private static final int ITERATIONS = 120_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    /** @return ملح عشوائي من 16 بايت بصيغة hex (32 حرفاً) */
    public static String newSalt() {
        byte[] b = new byte[16];
        RANDOM.nextBytes(b);
        return hex(b);
    }

    /**
     * @param salt     الملح الخاص بالمستخدم
     * @param password كلمة المرور الصريحة
     * @return التجزئة بالصيغة الجديدة
     */
    public static String hash(String salt, String password) {
        return PREFIX + ITERATIONS + "$" + pbkdf2(salt, password, ITERATIONS);
    }

    /**
     * @param salt         الملح المخزن
     * @param password     كلمة المرور المدخلة
     * @param expectedHash التجزئة المخزنة (جديدة أو قديمة)
     * @return true إن تطابقت
     */
    public static boolean verify(String salt, String password, String expectedHash) {
        if (salt == null || password == null || expectedHash == null) return false;
        String actual;
        if (expectedHash.startsWith(PREFIX)) {
            String[] parts = expectedHash.split("\\$");
            if (parts.length != 3) return false;
            actual = PREFIX + parts[1] + "$" + pbkdf2(salt, password, Integer.parseInt(parts[1]));
        } else {
            actual = legacySha256(salt, password);
        }
        return MessageDigest.isEqual(actual.getBytes(StandardCharsets.UTF_8), expectedHash.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * @return true إن كانت التجزئة المخزنة بالصيغة القديمة وتحتاج ترقية
     *
     * @param storedHash قيمة storedHash
     */
    public static boolean needsUpgrade(String storedHash) {
        return storedHash == null || !storedHash.startsWith(PREFIX);
    }

    private static String pbkdf2(String salt, String password, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), iterations, 256);
            return hex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private static String legacySha256(String salt, String password) {
        try {
            return hex(MessageDigest.getInstance("SHA-256").digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
