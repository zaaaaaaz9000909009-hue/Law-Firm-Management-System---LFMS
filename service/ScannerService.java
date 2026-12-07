package lfms.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import lfms.util.AppConfig;

/**
 * المسح الضوئي على ويندوز وماك ولينكس بثلاث طرق، وتُختار تلقائياً:
 * <ol>
 *   <li><b>WIA</b> (ويندوز): نافذة المسح المعتادة لأي سكانر له تعريف في ويندوز.</li>
 *   <li><b>SANE</b> (ماك/لينكس): الأمر scanimage (على ماك: <code>brew install sane-backends</code>).</li>
 *   <li><b>سكانر الشبكة eSCL/AirScan</b> (أي نظام): معظم الطابعات متعددة الوظائف الحديثة تدعمه بلا تعريفات؛
 *       تكتب عنوان IP للجهاز مرة واحدة (الإعداد scanner.escl.host).</li>
 * </ol>
 * الإعداد scanner.mode يفرض طريقة واحدة: auto (الافتراضي) أو wia أو sane أو escl.
 */
public final class ScannerService {
    /** استثناء خاص: لا توجد طريقة مسح مهيأة على هذا الجهاز (يطلب منه إدخال سكانر شبكة مثلاً) */
    public static class NotConfiguredException extends IOException {
        private static final long serialVersionUID = 1L;

        /** @param message شرح الخيارات المتاحة للمستخدم */
        public NotConfiguredException(String message) { super(message); }
    }

    private static final String ESCL_NS = "http://schemas.hp.com/imaging/escl/2011/05/03";
    private static final String PWG_NS = "http://www.pwg.org/schemas/2010/12/sm";

    private ScannerService() { }

    private static boolean isWindows() { return System.getProperty("os.name", "").toLowerCase().contains("win"); }

    /** @return true إن كان المسح من البرنامج ممكناً بإحدى الطرق على هذا الجهاز (أو يمكن ضبطه) */
    public static boolean isSupported() { return true; }

    /** @return مسار الأمر scanimage إن وُجد، وإلا null */
    public static String findScanimage() {
        String configured = AppConfig.get("scanner.sane.path");
        if (!configured.isEmpty() && new File(configured).isFile()) return configured;
        for (String d : new String[]{"/opt/homebrew/bin", "/usr/local/bin", "/usr/bin", "/opt/local/bin"}) {
            File f = new File(d, "scanimage");
            if (f.isFile() && f.canExecute()) return f.getPath();
        }
        return null;
    }

    /** @return عنوان سكانر الشبكة المضبوط أو فارغ */
    public static String esclHost() { return AppConfig.get("scanner.escl.host"); }

    /**
     * يحفظ عنوان سكانر الشبكة (eSCL) في الإعدادات.
     *
     * @param host عنوان IP أو اسم الجهاز، مع منفذ اختياري (مثل 192.168.1.50 أو 192.168.1.50:8080)
     */
    public static void setEsclHost(String host) {
        AppConfig.set("scanner.escl.host", host == null ? "" : host.trim());
        try { AppConfig.save(); } catch (IOException ignored) { /* يبقى الإعداد في الذاكرة لهذه الجلسة */ }
    }

    /**
     * يمسح مستنداً بالطريقة المناسبة.
     *
     * @return ملف الصورة الممسوحة، أو null إن ألغى المستخدم المسح
     * @throws NotConfiguredException إن لم تتوفر أي طريقة مسح (ليُطلب عنوان سكانر شبكة)
     * @throws IOException            عند فشل المسح
     */
    public static File scan() throws IOException {
        String mode = AppConfig.get("scanner.mode").trim().toLowerCase();
        if (mode.isEmpty()) mode = "auto";
        switch (mode) {
            case "wia":  return scanWia();
            case "sane": return scanSane();
            case "escl": return scanEscl(esclHost());
            default:     break;
        }
        if (isWindows()) {
            try {
                return scanWia();
            } catch (IOException e) {
                // لا سكانر في ويندوز لكن سكانر الشبكة مضبوط: نجرّبه بدل الفشل
                if (!esclHost().isEmpty() && e.getMessage() != null && e.getMessage().contains("لم يُعثر")) return scanEscl(esclHost());
                throw e;
            }
        }
        if (findScanimage() != null) return scanSane();
        if (!esclHost().isEmpty()) return scanEscl(esclHost());
        throw new NotConfiguredException(
                "لا توجد طريقة مسح مباشر مهيأة على هذا الجهاز.\n"
                + "• سكانر/طابعة على الشبكة تدعم AirScan: اكتب عنوان IP الخاص بها.\n"
                + "• أو ثبّت SANE:  brew install sane-backends  (ماك).\n"
                + "• أو امسح ببرنامج السكانر (Image Capture) واحفظ الملف ثم استخدم \"من الكمبيوتر\".");
    }

    // ------------------------------------------------------------------ WIA (ويندوز)

    private static File scanWia() throws IOException {
        if (!isWindows()) throw new IOException("طريقة WIA متاحة على ويندوز فقط. استخدم SANE أو سكانر الشبكة (eSCL).");
        File base = File.createTempFile("lfms_scan_", "");
        base.delete();
        String path = base.getAbsolutePath().replace("'", "''");
        // 1 = سكانر، 1 = ألوان، صيغة PNG المطلوبة (إن أعطى الجهاز صيغة أخرى نستخدم امتدادها الفعلي)
        String script = "$ErrorActionPreference='Stop';try{"
                + "$d=New-Object -ComObject WIA.CommonDialog;"
                + "$i=$d.ShowAcquireImage(1,1,0,'{B96B3CAF-0728-11D3-9D7B-0000F81EF32E}',$false,$true,$false);"
                + "if($i -eq $null){'CANCEL'}else{$e=$i.FileExtension;$i.SaveFile('" + path + ".'+$e);'OK:'+$e}"
                + "}catch{'ERR:'+$_.Exception.Message}";
        String encoded = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
        ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-STA", "-EncodedCommand", encoded);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) out.append(line.trim()).append('\n');
        }
        try {
            if (!p.waitFor(15, TimeUnit.MINUTES)) { p.destroyForcibly(); throw new IOException("انتهت مهلة المسح الضوئي"); }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        String res = out.toString();
        int k = res.indexOf("OK:");
        if (k >= 0) {
            String ext = res.substring(k + 3).split("\\s")[0].trim();
            File f = new File(base.getAbsolutePath() + "." + ext);
            if (f.exists()) { f.deleteOnExit(); return f; }
        }
        if (res.contains("CANCEL")) return null;
        String msg = res.contains("ERR:") ? res.substring(res.indexOf("ERR:") + 4).trim() : res.trim();
        if (msg.contains("0x80210015") || msg.toLowerCase().contains("no scanner") || msg.contains("No scanners"))
            msg = "لم يُعثر على سكانر متصل. تأكد من توصيله وتثبيت تعريفه في ويندوز (أو اضبط سكانر الشبكة).";
        throw new IOException("تعذر المسح الضوئي: " + msg);
    }

    // ------------------------------------------------------------------ SANE (ماك / لينكس)

    private static File scanSane() throws IOException {
        String exe = findScanimage();
        if (exe == null)
            throw new IOException("الأمر scanimage غير مثبت. على ماك نفّذ في Terminal:  brew install sane-backends");
        File out = File.createTempFile("lfms_scan_", ".png");
        out.deleteOnExit();
        ProcessBuilder pb = new ProcessBuilder(exe, "--format=png", "--resolution", "200", "--mode", "Color");
        pb.redirectOutput(out);
        File err = File.createTempFile("lfms_scan_err_", ".txt");
        err.deleteOnExit();
        pb.redirectError(err);
        Process p = pb.start();
        try {
            if (!p.waitFor(5, TimeUnit.MINUTES)) { p.destroyForcibly(); throw new IOException("انتهت مهلة المسح الضوئي"); }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (p.exitValue() != 0 || out.length() == 0) {
            String msg = new String(Files.readAllBytes(err.toPath()), StandardCharsets.UTF_8).trim();
            if (msg.toLowerCase().contains("no scanners") || msg.toLowerCase().contains("no sane devices"))
                msg = "لم يُعثر على سكانر يدعمه SANE. تأكد من توصيله وتشغيله، أو استخدم سكانر الشبكة (eSCL).";
            throw new IOException("تعذر المسح الضوئي: " + (msg.isEmpty() ? "خطأ غير معروف" : msg));
        }
        return out;
    }

    // ------------------------------------------------------------------ eSCL / AirScan (كل الأنظمة)

    /**
     * يمسح من سكانر على الشبكة بالبروتوكول eSCL (AirScan) عبر HTTP، بلا حاجة لتعريفات.
     * يقبل العنوان بصيغ: 192.168.1.50 أو 192.168.1.50:8080 أو http://... أو https://...
     *
     * @param hostSpec عنوان الجهاز
     * @return ملف الصورة
     * @throws IOException إن تعذر الوصول للجهاز أو فشل المسح
     */
    public static File scanEscl(String hostSpec) throws IOException {
        if (hostSpec == null || hostSpec.trim().isEmpty())
            throw new NotConfiguredException("لم يُضبط عنوان سكانر الشبكة (اكتب عنوان IP للسكانر).");
        String base = hostSpec.trim();
        if (!base.startsWith("http://") && !base.startsWith("https://")) base = "http://" + base;
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<scan:ScanSettings xmlns:scan=\"" + ESCL_NS + "\" xmlns:pwg=\"" + PWG_NS + "\">"
                + "<pwg:Version>2.0</pwg:Version>"
                + "<pwg:ScanRegions><pwg:ScanRegion>"
                + "<pwg:ContentRegionUnits>escl:ThreeHundredthsOfInches</pwg:ContentRegionUnits>"
                + "<pwg:XOffset>0</pwg:XOffset><pwg:YOffset>0</pwg:YOffset><pwg:Width>2480</pwg:Width><pwg:Height>3508</pwg:Height>"
                + "</pwg:ScanRegion></pwg:ScanRegions>"
                + "<scan:DocumentFormatExt>image/jpeg</scan:DocumentFormatExt>"
                + "<scan:InputSource>Platen</scan:InputSource>"
                + "<scan:ColorMode>RGB24</scan:ColorMode>"
                + "<scan:XResolution>200</scan:XResolution><scan:YResolution>200</scan:YResolution>"
                + "</scan:ScanSettings>";
        String location;
        HttpURLConnection c = open(base + "/eSCL/ScanJobs", "POST", 15000);
        try {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "text/xml");
            try (OutputStream os = c.getOutputStream()) { os.write(body.getBytes(StandardCharsets.UTF_8)); }
            int code = c.getResponseCode();
            location = c.getHeaderField("Location");
            if (code != 201 || location == null)
                throw new IOException("رفض السكانر طلب المسح (رمز " + code + "). تأكد أن الجهاز يدعم AirScan/eSCL وأن الورقة على الزجاج.");
        } catch (java.net.ConnectException | java.net.SocketTimeoutException | java.net.UnknownHostException e) {
            throw new IOException("تعذر الوصول إلى السكانر على " + hostSpec + ". تأكد من العنوان ومن أن الجهاز والكمبيوتر على الشبكة نفسها.");
        } finally { c.disconnect(); }
        if (location.startsWith("/")) location = base + location;

        long deadline = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(2);
        while (System.currentTimeMillis() < deadline) {
            HttpURLConnection g = open(location + "/NextDocument", "GET", 30000);
            try {
                int code = g.getResponseCode();
                if (code == 200) {
                    File out = File.createTempFile("lfms_scan_", ".jpg");
                    out.deleteOnExit();
                    try (InputStream in = g.getInputStream()) { Files.copy(in, out.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); }
                    deleteJob(location);
                    if (out.length() == 0) throw new IOException("استلمنا صورة فارغة من السكانر");
                    return out;
                }
                if (code == 503 || code == 409) { sleep(1000); continue; }   // الجهاز ما زال يمسح
                if (code == 404) throw new IOException("لم يُنتج السكانر أي صفحة (404). تأكد من وضع الورقة.");
                throw new IOException("استجابة غير متوقعة من السكانر (رمز " + code + ")");
            } finally { g.disconnect(); }
        }
        throw new IOException("انتهت مهلة انتظار السكانر");
    }

    private static HttpURLConnection open(String url, String method, int timeoutMs) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        if (c instanceof javax.net.ssl.HttpsURLConnection) trustLocalScanner((javax.net.ssl.HttpsURLConnection) c);
        c.setRequestMethod(method);
        c.setConnectTimeout(timeoutMs);
        c.setReadTimeout(timeoutMs);
        return c;
    }

    /** السكانرات تستعمل شهادة موقّعة ذاتياً؛ نقبلها لهذا الاتصال المحلي فقط (لا يتأثر بقية البرنامج) */
    private static void trustLocalScanner(javax.net.ssl.HttpsURLConnection c) {
        try {
            javax.net.ssl.TrustManager[] all = {new javax.net.ssl.X509TrustManager() {
                @Override public void checkClientTrusted(java.security.cert.X509Certificate[] x, String a) { }
                @Override public void checkServerTrusted(java.security.cert.X509Certificate[] x, String a) { }
                @Override public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
            }};
            javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
            ctx.init(null, all, new java.security.SecureRandom());
            c.setSSLSocketFactory(ctx.getSocketFactory());
            c.setHostnameVerifier((h, s) -> true);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private static void deleteJob(String location) {
        try {
            HttpURLConnection d = open(location, "DELETE", 5000);
            d.getResponseCode();
            d.disconnect();
        } catch (IOException ignored) { /* تنظيف اختياري */ }
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
