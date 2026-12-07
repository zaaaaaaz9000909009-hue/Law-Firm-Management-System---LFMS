package lfms.tests;

import static lfms.tests.MiniTest.*;

import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lfms.dao.*;
import lfms.exception.*;
import lfms.model.*;
import lfms.model.Enums.*;
import lfms.service.*;
import lfms.util.*;

/**
 * اختبارات آلية لمنطق المنظومة: أول تشغيل بلا حسابات افتراضية، كلمات المرور وقفل الحساب، الصلاحيات في طبقة الخدمات،
 * عزل بيانات المحامي، القفل المتفائل، المعاملات، الفواتير والجلسات، التشفير، المسح الضوئي (eSCL وSANE)، وترقية قاعدة قديمة.
 * التشغيل: tools/run-tests.sh (أو .bat). تعمل على قاعدة SQLite مؤقتة ولا تمس بياناتك.
 */
public class AllTests {
    private static final AuthService AUTH = new AuthService();
    private static final String ADMIN_PW = "Boss2026pass";
    private static int clientA, clientB, lawyerId, bossId;

    public static void main(String[] args) throws Exception {
        File tmp = File.createTempFile("lfms-test", ".db");
        tmp.delete();
        AppConfig.set("db.mode", "sqlite");
        AppConfig.set("sqlite.file", tmp.getAbsolutePath());
        DB.reset();

        System.out.println("== كلمات المرور ==");
        passwordTests();
        System.out.println("== أول تشغيل وتسجيل الدخول والقفل ==");
        firstRunAndLoginTests();
        System.out.println("== إدارة المستخدمين والصلاحيات ==");
        userAndGuardTests();
        System.out.println("== عزل بيانات المحامي ==");
        isolationTests();
        System.out.println("== القفل المتفائل والمعاملات ==");
        concurrencyTests();
        System.out.println("== الفواتير والجلسات ==");
        billingAndSessionTests();
        System.out.println("== التشفير ==");
        cryptoTests();
        System.out.println("== المسح الضوئي ==");
        scannerTests();
        String legacy = System.getProperty("lfms.legacyDb");
        if (legacy != null) {
            System.out.println("== ترقية قاعدة قديمة ==");
            upgradeTests(new File(legacy));
        }
        System.exit(MiniTest.summary() == 0 ? 0 : 1);
    }

    private static void passwordTests() {
        test("PBKDF2: تجزئة صحيحة وتتحقق", () -> {
            String salt = PasswordUtil.newSalt();
            String h = PasswordUtil.hash(salt, "Secret123");
            isTrue(h.startsWith("pbkdf2$120000$"), "الصيغة");
            isTrue(PasswordUtil.verify(salt, "Secret123", h), "صحيحة");
            isTrue(!PasswordUtil.verify(salt, "secret123", h), "خاطئة");
            isTrue(!PasswordUtil.needsUpgrade(h), "لا تحتاج ترقية");
        });
        test("التجزئة القديمة SHA-256 ما زالت تُقبل وتُعلَّم للترقية", () -> {
            String legacy = sha("abc", "old12345");
            isTrue(PasswordUtil.verify("abc", "old12345", legacy), "قديمة صحيحة");
            isTrue(PasswordUtil.needsUpgrade(legacy), "تحتاج ترقية");
        });
        test("سياسة كلمة المرور", () -> {
            throwsEx(ValidationException.class, () -> PasswordPolicy.check("short1", "u"), "قصيرة");
            throwsEx(ValidationException.class, () -> PasswordPolicy.check("onlyletters", "u"), "بلا رقم");
            throwsEx(ValidationException.class, () -> PasswordPolicy.check("12345678", "u"), "بلا حرف");
            throwsEx(ValidationException.class, () -> PasswordPolicy.check("Ahmed2026", "ahmed2026"), "تساوي الاسم");
            PasswordPolicy.check("Good2026pw", "ahmed");
        });
    }

    private static void firstRunAndLoginTests() {
        test("أول تشغيل: لا حسابات افتراضية ولا يمكن الدخول بكلمات مرور معروفة", () -> {
            isTrue(AUTH.needsSetup(), "القاعدة فارغة");
            for (String[] d : new String[][]{{"manager", "manager123"}, {"lawyer", "lawyer123"}, {"secretary", "secretary123"}, {"admin", "admin"}})
                throwsEx(AuthenticationException.class, () -> AUTH.login(d[0], d[1]), "لا حساب افتراضي " + d[0]);
        });
        test("إنشاء المدير الأول: يرفض الضعيف، ثم ينجح مرة واحدة فقط", () -> {
            throwsEx(ValidationException.class, () -> AUTH.createFirstAdmin("boss", "المدير", "weak"), "كلمة ضعيفة");
            throwsEx(ValidationException.class, () -> AUTH.createFirstAdmin("ab", "المدير", ADMIN_PW), "اسم قصير");
            throwsEx(ValidationException.class, () -> AUTH.createFirstAdmin("boss", " ", ADMIN_PW), "اسم كامل فارغ");
            AUTH.createFirstAdmin("boss", "صاحب المكتب", ADMIN_PW);
            isTrue(!AUTH.needsSetup(), "لم يعد أول تشغيل");
            throwsEx(PermissionDeniedException.class, () -> AUTH.createFirstAdmin("evil", "x", "Evil2026pass"), "ثاني مدير بلا تسجيل دخول مرفوض");
            User boss = AUTH.login("boss", ADMIN_PW);
            eq(Role.MANAGING_ATTORNEY, boss.getRole(), "دور المدير");
            bossId = boss.getId();
            AUTH.logout();
        });
        test("كلمة مرور خاطئة ومستخدم غير موجود: رسالة موحدة", () -> {
            throwsEx(AuthenticationException.class, () -> AUTH.login("boss", "wrong"), "خاطئة");
            throwsEx(AuthenticationException.class, () -> AUTH.login("nobody", "x"), "غير موجود");
        });
        test("قفل الحساب بعد 5 محاولات خاطئة حتى مع كلمة المرور الصحيحة", () -> {
            AUTH.login("boss", ADMIN_PW);
            new UserService().save(user("locky", Role.SECRETARY), "Locky2026pass", true);
            AUTH.logout();
            for (int i = 0; i < AuthService.MAX_ATTEMPTS; i++) {
                try { AUTH.login("locky", "bad" + i); } catch (AuthenticationException ignored) { }
            }
            try { AUTH.login("locky", "Locky2026pass"); throw new AssertionError("كان يجب أن يُقفل"); }
            catch (AuthenticationException e) { isTrue(e.getMessage().contains("مقفل"), "رسالة القفل: " + e.getMessage()); }
            new UserDao().clearFailures(new UserDao().findByUsername("locky").getId());
            AUTH.login("locky", "Locky2026pass");
            AUTH.logout();
        });
        test("ترقية تجزئة قديمة إلى PBKDF2 عند أول دخول", () -> {
            try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users(username,salt,password_hash,full_name,role) VALUES('oldy','s1',?,?,'ASSOCIATE')")) {
                ps.setString(1, sha("s1", "OldPass99"));
                ps.setString(2, "قديم");
                ps.executeUpdate();
            } catch (Exception e) { throw new RuntimeException(e); }
            AUTH.login("oldy", "OldPass99");
            AUTH.logout();
            try (Connection c = DB.get(); ResultSet rs = c.createStatement().executeQuery("SELECT password_hash FROM users WHERE username='oldy'")) {
                rs.next();
                isTrue(rs.getString(1).startsWith("pbkdf2$"), "رُقّيت التجزئة");
            } catch (java.sql.SQLException e) { throw new RuntimeException(e); }
            AUTH.login("oldy", "OldPass99");
            AUTH.logout();
        });
    }

    private static void userAndGuardTests() {
        test("إنشاء مستخدم: سياسة كلمة المرور واسم الدخول والتكرار", () -> {
            AUTH.login("boss", ADMIN_PW);
            UserService us = new UserService();
            throwsEx(ValidationException.class, () -> us.save(user("u1", Role.SECRETARY), "weak", true), "كلمة ضعيفة");
            throwsEx(ValidationException.class, () -> us.save(user("ab", Role.SECRETARY), "Strong2026x", true), "اسم قصير");
            us.save(user("lawyer1", Role.ASSOCIATE), "Lawyer2026pw", true);
            us.save(user("sec1", Role.SECRETARY), "Secret2026pw", true);
            throwsEx(ValidationException.class, () -> us.save(user("sec1", Role.SECRETARY), "Secret2026pw", true), "تكرار");
            lawyerId = new UserDao().findByUsername("lawyer1").getId();
            AUTH.logout();
        });
        test("المدير يعيد تعيين كلمة مرور مستخدم من شاشة المستخدمين (القديمة تتوقف)", () -> {
            AUTH.login("boss", ADMIN_PW);
            UserService us = new UserService();
            User u = new UserDao().findByUsername("sec1");
            us.save(u, "NewSecret2026", false);
            throwsEx(ValidationException.class, () -> us.save(u, "weak", false), "كلمة جديدة ضعيفة");
            AUTH.logout();
            throwsEx(AuthenticationException.class, () -> AUTH.login("sec1", "Secret2026pw"), "القديمة لا تعمل");
            AUTH.login("sec1", "NewSecret2026");
            AUTH.logout();
        });
        test("المحامي لا يستطيع إضافة موكل ولا إدارة المستخدمين (منع في طبقة الخدمات)", () -> {
            AUTH.login("lawyer1", "Lawyer2026pw");
            throwsEx(PermissionDeniedException.class, () -> new ClientService().create(newClient("ممنوع")), "إضافة موكل");
            throwsEx(PermissionDeniedException.class, () -> new UserService().save(user("hacker", Role.MANAGING_ATTORNEY), "Hacker2026pw", true), "إنشاء مدير");
            AUTH.logout();
        });
        test("بلا تسجيل دخول: أي عملية محمية تُرفض", () -> {
            throwsEx(AuthenticationException.class, () -> new ClientService().create(newClient("x")), "بلا جلسة");
        });
    }

    private static void isolationTests() {
        test("المحامي يرى القضايا المسندة إليه فقط", () -> {
            AUTH.login("boss", ADMIN_PW);
            ClientService cs = new ClientService();
            clientA = cs.create(newClient("الموكل أ"));
            clientB = cs.create(newClient("الموكل ب"));
            CaseService cases = new CaseService();
            LegalCase ca = newCase("قضية أ", clientA, lawyerId);
            LegalCase cb = newCase("قضية ب", clientB, bossId);
            cases.create(ca);
            cases.create(cb);
            SessionService ss = new SessionService();
            ss.save(newSession(ca.getId()));
            ss.save(newSession(cb.getId()));
            BillingService bs = new BillingService();
            bs.createInvoice(ca, new BigDecimal("1000"), new ArrayList<InvoiceItem>(), "");
            bs.createInvoice(cb, new BigDecimal("2000"), new ArrayList<InvoiceItem>(), "");
            AUTH.logout();

            User me = AUTH.login("lawyer1", "Lawyer2026pw");
            List<LegalCase> mine = new CaseDao().search("", me);
            eq(1, mine.size(), "قضية واحدة");
            eq("قضية أ", mine.get(0).getTitle(), "قضيته");
            eq(1, new SessionDao().search("", me).size(), "جلسة قضيته فقط");
            AUTH.logout();
            eq(2, new CaseDao().search("", AUTH.login("boss", ADMIN_PW)).size(), "المدير يرى الكل");
            AUTH.logout();
        });
    }

    private static void concurrencyTests() {
        test("القفل المتفائل للموكل: التعديل الثاني المتأخر يُرفض", () -> {
            AUTH.login("boss", ADMIN_PW);
            ClientDao dao = new ClientDao();
            Client first = dao.search("الموكل أ").get(0);
            Client second = dao.search("الموكل أ").get(0);
            first.setPhone("0911111111");
            new ClientService().update(first);
            second.setPhone("0922222222");
            throwsEx(StaleDataException.class, () -> new ClientService().update(second), "تعديل قديم");
            eq("0911111111", dao.search("الموكل أ").get(0).getPhone(), "بقي تعديل الأول");
            new ClientService().update(first);   // نفس الكائن يمكنه التعديل ثانية (زاد إصداره)
        });
        test("القفل المتفائل للقضية", () -> {
            CaseDao dao = new CaseDao();
            User m = AppSession.getUser();
            LegalCase x = dao.search("قضية أ", m).get(0), y = dao.search("قضية أ", m).get(0);
            x.setCourtName("محكمة 1");
            new CaseService().update(x);
            y.setCourtName("محكمة 2");
            throwsEx(StaleDataException.class, () -> new CaseService().update(y), "قضية قديمة");
        });
        test("معاملة: فشل فريق القضية في المنتصف يُبقي الفريق القديم", () -> {
            CaseDao dao = new CaseDao();
            LegalCase c = dao.search("قضية أ", AppSession.getUser()).get(0);
            dao.setTeam(c.getId(), Arrays.asList(lawyerId));
            throwsEx(DataException.class, () -> dao.setTeam(c.getId(), Arrays.asList(bossId, 987654)), "مفتاح أجنبي خاطئ");
            eq(Arrays.asList(lawyerId), dao.teamIds(c.getId()), "الفريق القديم لم يتغير");
        });
    }

    private static void billingAndSessionTests() {
        test("الدفعة الأكبر من المتبقي تُرفض، والحالة تتغير جزئي ثم مسدد", () -> {
            User m = AppSession.getUser();
            BillingService bs = new BillingService();
            BillingDao dao = new BillingDao();
            Invoice inv = dao.search("", m).get(dao.search("", m).size() - 1);
            BigDecimal total = inv.getTotal();
            throwsEx(BusinessRuleException.class, () -> bs.addPayment(inv, total.add(BigDecimal.ONE), "نقدي"), "دفعة زائدة");
            throwsEx(ValidationException.class, () -> bs.addPayment(inv, BigDecimal.ZERO, "نقدي"), "صفر");
            bs.addPayment(inv, new BigDecimal("100"), "نقدي");
            Invoice after = dao.search("", m).get(dao.search("", m).size() - 1);
            eq(InvoiceStatus.PARTIAL, after.getStatus(), "جزئي");
            bs.addPayment(after, after.getBalance(), "نقدي");
            eq(InvoiceStatus.PAID, dao.search("", m).get(dao.search("", m).size() - 1).getStatus(), "مسدد");
        });
        test("أتعاب: مقطوعة وساعات ونسبة", () -> {
            LegalCase c = new LegalCase();
            c.setFeeType(FeeType.FIXED);
            c.setFeeValue(new BigDecimal("500"));
            eq(0, new BigDecimal("500").compareTo(lfms.billing.FeeFactory.create(c, BigDecimal.ZERO).calculate()), "مقطوعة");
            c.setFeeType(FeeType.HOURLY);
            c.setFeeValue(new BigDecimal("100"));
            eq(0, new BigDecimal("350").compareTo(lfms.billing.FeeFactory.create(c, new BigDecimal("3.5")).calculate()), "ساعات");
            c.setFeeType(FeeType.PERCENTAGE);
            c.setFeeValue(new BigDecimal("10"));
            c.setClaimAmount(new BigDecimal("50000"));
            eq(0, new BigDecimal("5000").compareTo(lfms.billing.FeeFactory.create(c, BigDecimal.ZERO).calculate()), "نسبة");
        });
        test("قرار الجلسة: تأجيل ينشئ جلسة جديدة (معاملة واحدة)، وحكم يحسب موعد الطعن", () -> {
            User m = AppSession.getUser();
            SessionService ss = new SessionService();
            SessionDao dao = new SessionDao();
            int before = dao.search("", m).size();
            CourtSession s = dao.search("", m).get(0);
            ss.recordDecision(s, Decision.ADJOURNED, "تأجيل", LocalDateTime.now().plusDays(20));
            eq(before + 1, dao.search("", m).size(), "جلسة جديدة");
            CourtSession j = dao.search("", m).get(1);
            ss.recordDecision(j, Decision.JUDGMENT, "حكم", null);
            CourtSession reread = dao.search("", m).stream().filter(x -> x.getId() == j.getId()).findFirst().get();
            eq(j.getSessionDate().toLocalDate().plusDays(AppConfig.APPEAL_DAYS), reread.getAppealDeadline(), "أجل الطعن");
        });
        AUTH.logout();
    }

    private static void cryptoTests() {
        test("التشفير: مفتاح عشوائي في القاعدة، ENC2، ويقرأ البيانات القديمة ENC", () -> {
            String enc = CryptoUtil.encrypt("رقم وطني 12345");
            isTrue(enc.startsWith("ENC2:"), "بادئة جديدة");
            eq("رقم وطني 12345", CryptoUtil.decrypt(enc), "ذهاب وإياب");
            eq("نص عادي", CryptoUtil.decrypt("نص عادي"), "نص غير مشفر");
            eq("قديم سري", CryptoUtil.decrypt(legacyEncrypt("قديم سري")), "بيانات بالمفتاح القديم");
            String key = new SettingsDao().get("crypto.key");
            isTrue(key != null && !key.isEmpty(), "المفتاح محفوظ في القاعدة");
        });
    }

    private static void scannerTests() {
        test("سكانر الشبكة eSCL: يرسل الطلب ويستلم الصورة وينظّف المهمة (خادم محاكى)", () -> {
            final byte[] image = "FAKE-JPEG-BYTES-1234567890".getBytes(StandardCharsets.UTF_8);
            final AtomicInteger polls = new AtomicInteger();
            final AtomicInteger deletes = new AtomicInteger();
            final StringBuilder posted = new StringBuilder();
            HttpServer srv;
            try {
                srv = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
                srv.createContext("/eSCL/ScanJobs", ex -> {
                    String path = ex.getRequestURI().getPath();
                    if (ex.getRequestMethod().equals("POST")) {
                        posted.append(new String(readAll(ex.getRequestBody()), StandardCharsets.UTF_8));
                        ex.getResponseHeaders().add("Location", "http://127.0.0.1:" + ex.getLocalAddress().getPort() + "/eSCL/ScanJobs/42");
                        ex.sendResponseHeaders(201, -1);
                    } else if (path.endsWith("/NextDocument")) {
                        if (polls.incrementAndGet() < 2) { ex.sendResponseHeaders(503, -1); }   // ما زال يمسح
                        else {
                            ex.sendResponseHeaders(200, image.length);
                            try (OutputStream os = ex.getResponseBody()) { os.write(image); }
                        }
                    } else if (ex.getRequestMethod().equals("DELETE")) {
                        deletes.incrementAndGet();
                        ex.sendResponseHeaders(200, -1);
                    }
                    ex.close();
                });
                srv.start();
            } catch (java.io.IOException e) { throw new RuntimeException(e); }
            try {
                AppConfig.set("scanner.mode", "escl");
                AppConfig.set("scanner.escl.host", "127.0.0.1:" + srv.getAddress().getPort());
                File f = ScannerService.scan();
                isTrue(f != null && f.exists(), "ملف الصورة");
                eq(new String(image, StandardCharsets.UTF_8), new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8), "محتوى الصورة");
                isTrue(posted.toString().contains("ScanSettings") && posted.toString().contains("image/jpeg"), "إعدادات المسح أُرسلت");
                isTrue(polls.get() >= 2, "انتظر حتى انتهى الجهاز (503 ثم 200)");
                eq(1, deletes.get(), "حُذفت مهمة المسح");
            } catch (java.io.IOException e) { throw new RuntimeException(e);
            } finally { srv.stop(0); AppConfig.set("scanner.mode", "auto"); AppConfig.set("scanner.escl.host", ""); }
        });
        test("سكانر الشبكة: عنوان غير موصول يعطي رسالة مفهومة", () -> {
            AppConfig.set("scanner.mode", "escl");
            AppConfig.set("scanner.escl.host", "127.0.0.1:1");
            try { ScannerService.scan(); throw new AssertionError("كان يجب أن يفشل"); }
            catch (java.io.IOException e) { isTrue(e.getMessage().contains("تعذر الوصول"), e.getMessage()); }
            finally { AppConfig.set("scanner.mode", "auto"); AppConfig.set("scanner.escl.host", ""); }
        });
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            test("SANE (ماك/لينكس): يشغّل scanimage ويحفظ الصورة (أمر محاكى)", () -> {
                try {
                    File fake = File.createTempFile("scanimage", ".sh");
                    Files.write(fake.toPath(), "#!/bin/sh\nprintf 'FAKE-PNG-DATA'\n".getBytes(StandardCharsets.UTF_8));
                    fake.setExecutable(true);
                    AppConfig.set("scanner.mode", "sane");
                    AppConfig.set("scanner.sane.path", fake.getAbsolutePath());
                    File f = ScannerService.scan();
                    eq("FAKE-PNG-DATA", new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8), "محتوى الصورة");
                } catch (java.io.IOException e) { throw new RuntimeException(e);
                } finally { AppConfig.set("scanner.mode", "auto"); AppConfig.set("scanner.sane.path", ""); }
            });
            test("بلا أي طريقة مسح مهيأة: يرمي NotConfiguredException ليُطلب عنوان سكانر الشبكة", () -> {
                if (ScannerService.findScanimage() != null) return;   // هذا الجهاز فيه SANE فعلاً
                try { ScannerService.scan(); throw new AssertionError("كان يجب أن يفشل"); }
                catch (ScannerService.NotConfiguredException e) { isTrue(e.getMessage().contains("AirScan"), "رسالة الخيارات"); }
                catch (java.io.IOException e) { throw new AssertionError("نوع الاستثناء خاطئ: " + e); }
            });
        }
    }

    private static void upgradeTests(File legacy) {
        test("ترقية قاعدة SQLite قديمة: تحتفظ بالبيانات والحسابات وتضيف أعمدة القفل", () -> {
            File copy = new File(legacy.getParentFile(), "upgrade-copy.db");
            try { Files.copy(legacy.toPath(), copy.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); }
            catch (Exception e) { throw new RuntimeException(e); }
            AppConfig.set("sqlite.file", copy.getAbsolutePath());
            DB.reset();
            isTrue(new ClientDao().search("").size() >= 1, "بقيت بيانات الموكلين");
            isTrue(!AUTH.needsSetup(), "الحسابات القديمة ما زالت موجودة (لا إعادة إعداد)");
            User m = AUTH.login("manager", "manager123");
            eq(Role.MANAGING_ATTORNEY, m.getRole(), "الدخول بالحساب القديم");
            AUTH.logout();
            throwsEx(AuthenticationException.class, () -> AUTH.login("manager", "bad"), "فشل يُسجَّل في عمود القفل الجديد");
            AUTH.login("manager", "manager123");
            AUTH.logout();
        });
    }

    // ---------------- أدوات مساعدة ----------------
    private static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        return b.toByteArray();
    }

    private static User user(String username, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setFullName("مستخدم " + username);
        u.setRole(role);
        u.setActive(true);
        return u;
    }

    private static Client newClient(String name) {
        Client c = new Client();
        c.setFullName(name);
        c.setType(ClientType.INDIVIDUAL);
        c.setCategory(ClientCategory.TEMPORARY);
        c.setPhone("0910000000");
        c.setNationalId("N-" + name);
        return c;
    }

    private static LegalCase newCase(String title, int clientId, int lawyerId) {
        LegalCase c = new LegalCase();
        c.setTitle(title);
        c.setCaseType(CaseType.CIVIL);
        c.setStage(Stage.PRIMARY);
        c.setStatus(CaseStatus.OPEN);
        c.setClientId(clientId);
        c.setLawyerId(lawyerId);
        c.setOpenedDate(java.time.LocalDate.now());
        c.setFeeType(FeeType.FIXED);
        c.setFeeValue(new BigDecimal("1000"));
        c.setClaimAmount(BigDecimal.ZERO);
        return c;
    }

    private static CourtSession newSession(int caseId) {
        CourtSession s = new CourtSession();
        s.setCaseId(caseId);
        s.setSessionDate(LocalDateTime.now().plusDays(5).withSecond(0).withNano(0));
        s.setCourtName("محكمة الاختبار");
        s.setDecision(Decision.PENDING);
        return s;
    }

    private static String sha(String salt, String pw) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest((salt + pw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : d) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    @SuppressWarnings("deprecation")
    private static String legacyEncrypt(String plain) {
        try {
            byte[] k = MessageDigest.getInstance("SHA-256").digest(AppConfig.SECRET.getBytes(StandardCharsets.UTF_8));
            byte[] iv = new byte[12];
            new java.security.SecureRandom().nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(Arrays.copyOf(k, 16), "AES"), new GCMParameterSpec(128, iv));
            byte[] ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return "ENC:" + Base64.getEncoder().encodeToString(out);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
