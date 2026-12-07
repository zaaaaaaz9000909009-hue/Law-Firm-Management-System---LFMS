package lfms.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lfms.dao.SettingsDao;

/**
 * تشفير البيانات الحساسة (الملاحظات الداخلية للقضايا + الرقم الوطني) بخوارزمية AES-GCM.
 * مفتاح التشفير عشوائي يُولَّد مرة واحدة لكل قاعدة بيانات ويُحفظ داخلها (جدول app_settings) فتشترك به كل الأجهزة،
 * ولا يوجد أي مفتاح ثابت داخل الكود. القيم القديمة (البادئة ENC:) ما زالت تُقرأ بالمفتاح القديم ثم تُعاد كتابتها بالجديد (ENC2:).
 * ملاحظة: من يملك القاعدة كاملة يملك المفتاح، فالتشفير يحمي من تسرّب الكود أو من قراءة الحقول بالصدفة، وليس من سرقة القاعدة.
 */
public final class CryptoUtil {
    private static final String PREFIX_V1 = "ENC:";
    private static final String PREFIX_V2 = "ENC2:";
    private static final String KEY_NAME = "crypto.key";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final SecretKeySpec LEGACY_KEY = legacyKey();

    private static volatile SecretKeySpec cached;
    private static volatile String cachedFor;

    private CryptoUtil() { }

    @SuppressWarnings("deprecation")
    private static SecretKeySpec legacyKey() {
        try {
            byte[] k = MessageDigest.getInstance("SHA-256").digest(AppConfig.SECRET.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(Arrays.copyOf(k, 16), "AES");
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    /** يحمّل (أو يولّد) مفتاح القاعدة الحالية. يُستدعى مبكراً بعد أول اتصال حتى لا يُولَّد المفتاح أثناء قراءة نتائج. */
    public static void warmUp() { key(); }

    private static SecretKeySpec key() {
        String id = AppConfig.dbUrl();
        SecretKeySpec k = cached;
        if (k != null && id.equals(cachedFor)) return k;
        synchronized (CryptoUtil.class) {
            SettingsDao dao = new SettingsDao();
            String b64 = dao.get(KEY_NAME);
            if (b64 == null) {
                byte[] raw = new byte[16];
                RANDOM.nextBytes(raw);
                dao.putIfAbsent(KEY_NAME, Base64.getEncoder().encodeToString(raw));
                b64 = dao.get(KEY_NAME);
            }
            cached = new SecretKeySpec(Base64.getDecoder().decode(b64), "AES");
            cachedFor = id;
            return cached;
        }
    }

    /**
     * @param plain النص الصريح
     * @return النص المشفر بالبادئة ENC2: (أو النص كما هو إن كان فارغاً)
     */
    public static String encrypt(String plain) {
        if (plain == null || plain.isEmpty()) return plain;
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(128, iv));
            byte[] ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return PREFIX_V2 + Base64.getEncoder().encodeToString(out);
        } catch (RuntimeException e) { throw e;
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    /**
     * @param text النص المخزن (مشفراً بـ ENC2 أو ENC القديم، أو نصاً عادياً)
     * @return النص الصريح، أو رسالة تنبيه إن تعذّر فك التشفير
     */
    public static String decrypt(String text) {
        if (text == null) return null;
        boolean v2 = text.startsWith(PREFIX_V2);
        if (!v2 && !text.startsWith(PREFIX_V1)) return text;
        try {
            byte[] all = Base64.getDecoder().decode(text.substring(v2 ? PREFIX_V2.length() : PREFIX_V1.length()));
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, v2 ? key() : LEGACY_KEY, new GCMParameterSpec(128, Arrays.copyOf(all, 12)));
            return new String(c.doFinal(all, 12, all.length - 12), StandardCharsets.UTF_8);
        } catch (Exception e) { return "[تعذر فك التشفير]"; }
    }
}
