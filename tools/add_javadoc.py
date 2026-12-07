#!/usr/bin/env python3
"""يضيف Javadoc (وصف + @param + @return) لكل دالة/منشئ عام أو محمي ينقصه، ووصفاً للفئات الناقصة. آمن لإعادة التشغيل."""
import os, re, sys

VERBS = [("get","يعيد"),("set","يضبط"),("is","يتحقق مما إذا كان"),("can","يتحقق من إمكانية"),("has","يتحقق من وجود"),
         ("find","يبحث عن"),("search","يبحث عن"),("insert","يضيف"),("create","ينشئ"),("add","يضيف"),("update","يعدّل"),
         ("delete","يحذف"),("remove","يزيل"),("save","يحفظ"),("load","يحمّل"),("reload","يعيد تحميل"),("show","يعرض"),
         ("open","يفتح"),("build","يبني"),("make","ينشئ"),("refresh","يحدّث"),("log","يسجّل"),("record","يسجّل"),
         ("apply","يطبّق"),("check","يتحقق من"),("verify","يتحقق من"),("hash","يحسب تجزئة"),("encrypt","يشفّر"),
         ("decrypt","يفك تشفير"),("login","يسجّل الدخول"),("logout","يسجّل الخروج"),("paint","يرسم"),("to","يحوّل إلى"),
         ("on","يعالج حدث"),("select","يحدد"),("reset","يعيد ضبط"),("clear","يمسح"),("list","يعرض قائمة"),
         ("run","ينفّذ"),("start","يبدأ"),("export","يصدّر"),("upload","يرفع"),("restore","يستعيد"),("backup","ينشئ نسخة احتياطية من"),
         ("calculate","يحسب"),("describe","يصف"),("suggested","يقترح"),("format","ينسّق"),("convert","يحوّل"),
         ("require","يشترط"),("validate","يتحقق من صحة"),("count","يعدّ"),("next","يعيد التالي من"),("new","ينشئ")]
PARAMS = {"id":"رقم السجل","q":"نص البحث","query":"نص البحث","viewer":"المستخدم الذي يعرض البيانات (لتقييد الرؤية حسب دوره)",
  "user":"المستخدم","u":"المستخدم","c":"الكائن المطلوب","s":"الكائن المطلوب","p":"الكائن أو المعامل المطلوب","sql":"أمر SQL مع علامات ?",
  "m":"المعامل","caseId":"رقم القضية","userId":"رقم المستخدم","clientId":"رقم الموكل","invoiceId":"رقم الفاتورة",
  "username":"اسم المستخدم","password":"كلمة المرور","role":"دور المستخدم","title":"العنوان","text":"النص","label":"النص الظاهر",
  "parent":"النافذة أو المكوّن الأب","msg":"الرسالة","message":"الرسالة","d":"التاريخ أو الكائن","date":"التاريخ","key":"المفتاح أو الاسم",
  "value":"القيمة","name":"الاسم","amount":"المبلغ","col":"اسم العمود","rs":"نتيجة الاستعلام (ResultSet) عند الصف الحالي",
  "c1":"اللون الأول","g":"سياق الرسم","g2":"سياق الرسم","w":"العرض","h":"الارتفاع","x":"الإحداثي الأفقي","y":"الإحداثي الرأسي",
  "e":"الحدث أو الاستثناء","ex":"الاستثناء","file":"الملف","f":"الملف","src":"الملف المصدر","target":"الملف الهدف","type":"النوع",
  "items":"العناصر","rows":"الصفوف","cols":"أسماء الأعمدة","columns":"أسماء الأعمدة","action":"الإجراء المطلوب تنفيذه",
  "onSave":"ما يُنفَّذ عند الحفظ","onCancel":"ما يُنفَّذ عند الإلغاء","onSelect":"ما يُنفَّذ عند الاختيار","onLogout":"ما يُنفَّذ عند تسجيل الخروج",
  "onChangePassword":"ما يُنفَّذ عند تغيير كلمة المرور","onLogin":"ما يُنفَّذ عند الدخول","days":"عدد الأيام","mysql":"true لقاعدة MySQL وfalse لـ SQLite",
  "plain":"النص الصريح","salt":"الملح العشوائي","data":"البيانات","path":"المسار","size":"الحجم","icon":"اسم الأيقونة","color":"اللون",
  "fee":"قيمة الأتعاب","expenses":"بنود المصروفات","notes":"الملاحظات","method":"طريقة الدفع","inv":"الفاتورة","decision":"القرار","nextDate":"موعد الجلسة القادمة أو null",
  "allowed":"الصلاحيات المسموحة","markHoursBilled":"true لتعليم ساعات العمل كمفوترة","hours":"عدد الساعات","from":"البداية","to":"النهاية",
  "isNew":"true للإضافة وfalse للتعديل","newPassword":"كلمة المرور الجديدة","oldPassword":"كلمة المرور الحالية","group":"مجموعة المستند","source":"مصدر المستند",
  "changeNote":"ملاحظة التغيير","tx":"أداة التنفيذ داخل المعاملة","work":"الأوامر المطلوب تنفيذها","failed":"عدد المحاولات الفاشلة","lockedUntil":"وقت انتهاء القفل",
  "approx":"التقريب","v":"القيمة","n":"العدد","i":"الترتيب","k":"المفتاح","t":"النص أو النوع","a":"المعامل الأول","b":"المعامل الثاني"}

def split_words(name):
    return [w.lower() for w in re.findall(r'[A-Z]?[a-z0-9]+|[A-Z]+(?![a-z])', name)]

def describe(name, is_ctor, cls, ret):
    if is_ctor: return "ينشئ كائن " + cls + "."
    words = split_words(name)
    if not words: return "ينفّذ العملية " + name + "."
    verb = None; rest = words
    for en, ar in VERBS:
        if words[0] == en:
            verb, rest = ar, words[1:]; break
    obj = " ".join(rest)
    if verb is None: return "ينفّذ العملية: " + " ".join(words) + "."
    return (verb + (" " + obj if obj else "")).strip() + "."

def split_params(s):
    out, depth, cur = [], 0, ""
    for ch in s:
        if ch == '<': depth += 1
        if ch == '>': depth -= 1
        if ch == ',' and depth == 0: out.append(cur.strip()); cur = ""
        else: cur += ch
    if cur.strip(): out.append(cur.strip())
    names = []
    for p in out:
        p = re.sub(r'@\w+(\([^)]*\))?\s*', '', p).replace('final ', '').strip()
        names.append(p.split()[-1].replace('...', ''))
    return names

DECL = re.compile(r'^(\s{4})(public|protected)\s+((?:static\s+|final\s+|abstract\s+|synchronized\s+)*)(?:(<[^>]+>)\s+)?(?:([^(){=;]+?)\s+)?(\w+)\s*\((.*)$')
CLASS = re.compile(r'^(public\s+)?(abstract\s+|final\s+)*(class|interface|enum)\s+(\w+)')
LAYER = {"model":"النماذج (Entities)","dao":"طبقة الوصول للبيانات (DAO)","service":"طبقة منطق الأعمال (Service)","ui":"الواجهة الرسومية (Swing)",
         "util":"الأدوات المساعدة","billing":"احتساب الأتعاب (Strategy Pattern)","exception":"الاستثناءات المخصصة"}

def process(path):
    src = open(path, encoding='utf-8').read().split('\n')
    pkg = os.path.basename(os.path.dirname(path))
    out, i, changed = [], 0, False
    clsname = None
    while i < len(src):
        line = src[i]
        mc = CLASS.match(line)
        if mc:
            clsname = mc.group(4)
            prev = out[-1].strip() if out else ''
            has_doc = prev.endswith('*/') or prev.startswith('@')
            if not has_doc:
                out.append('/** ' + ('الفئة ' if mc.group(3)=='class' else 'الواجهة ' if mc.group(3)=='interface' else 'القائمة ') + clsname + ' ضمن ' + LAYER.get(pkg,pkg) + '. */')
                changed = True
        m = DECL.match(line)
        if m and clsname and not line.rstrip().endswith(';') or (m and clsname and 'abstract' in (m.group(3) or '')):
            indent, mods, tparam, ret, name, rest = m.group(1), m.group(3) or '', m.group(4), m.group(5), m.group(6), m.group(7)
            if ret is not None and ('=' in ret or ret.startswith('new ')):
                out.append(line); i += 1; continue   # حقل بقيمة ابتدائية وليس دالة
            if ret is None and name != clsname:
                out.append(line); i += 1; continue   # ليست دالة (مثلاً سطر غير مفهوم)
            if ret and re.search(r'\b(class|interface|enum)\b', ret):
                out.append(line); i += 1; continue
            # اجمع التوقيع حتى القوس الأخير للمعاملات
            sig = rest
            j = i
            def close_index(t):
                depth = 1
                for idx, ch in enumerate(t):
                    if ch == '(': depth += 1
                    elif ch == ')':
                        depth -= 1
                        if depth == 0: return idx
                return -1
            while close_index(sig) < 0 and j + 1 < len(src):
                j += 1; sig += ' ' + src[j].strip()
            ci = close_index(sig)
            paramstr = sig[:ci] if ci >= 0 else ''
            params = split_params(paramstr)
            is_ctor = ret is None
            is_void = ret == 'void'
            # هل فوقها @Override ؟
            k = len(out) - 1
            anns = []
            while k >= 0 and out[k].strip().startswith('@'):
                anns.append(out[k].strip()); k -= 1
            if any(a.startswith('@Override') for a in anns):
                out.append(line); i += 1; continue
            doc_end = k if (k >= 0 and out[k].strip().endswith('*/')) else None
            if doc_end is None:
                desc = describe(name, is_ctor, clsname, ret)
                tags = ['/**', indent + ' * ' + desc]
                lines = [indent + '/**', indent + ' * ' + desc]
                if params or (not is_ctor and not is_void): lines.append(indent + ' *')
                for p in params: lines.append(indent + ' * @param ' + p + ' ' + PARAMS.get(p, 'قيمة ' + p))
                if not is_ctor and not is_void:
                    if name.startswith('is') or name.startswith('can') or name.startswith('has'): rd = 'true إن تحقق الشرط'
                    elif name.startswith('get'): rd = 'قيمة ' + ' '.join(split_words(name)[1:])
                    else: rd = 'نتيجة العملية'
                    lines.append(indent + ' * @return ' + rd)
                lines.append(indent + ' */')
                # أدرجها قبل الـ annotations
                insert_at = len(out) - len(anns)
                out[insert_at:insert_at] = lines
                changed = True
            else:
                # تعليق موجود: أضف الوسوم الناقصة
                ds = doc_end
                while ds >= 0 and '/**' not in out[ds]: ds -= 1
                block = '\n'.join(out[ds:doc_end+1])
                add = []
                for p in params:
                    if '@param ' + p + ' ' not in block and ('@param ' + p + '\n') not in block: add.append('@param ' + p + ' ' + PARAMS.get(p, 'قيمة ' + p))
                if not is_ctor and not is_void and '@return' not in block:
                    if name.startswith(('is','can','has')): add.append('@return true إن تحقق الشرط')
                    elif name.startswith('get'): add.append('@return قيمة ' + ' '.join(split_words(name)[1:]))
                    else: add.append('@return نتيجة العملية')
                if add:
                    if ds == doc_end:  # تعليق في سطر واحد /** text */
                        text = re.sub(r'^\s*/\*\*\s*|\s*\*/\s*$', '', out[ds])
                        out[ds:ds+1] = [indent + '/**', indent + ' * ' + text, indent + ' *'] + [indent + ' * ' + a for a in add] + [indent + ' */']
                    else:
                        closing = out[doc_end]
                        body_has_tags = any(l.strip().startswith('* @') for l in out[ds:doc_end+1])
                        ins = ([] if body_has_tags else [indent + ' *']) + [indent + ' * ' + a for a in add]
                        out[doc_end:doc_end] = ins
                    changed = True
        out.append(line)
        i += 1
    if changed:
        open(path, 'w', encoding='utf-8').write('\n'.join(out))
    return changed

root = sys.argv[1]
n = 0
for d, _, fs in os.walk(root):
    for f in fs:
        if f.endswith('.java') and f != 'package-info.java':
            if process(os.path.join(d, f)): n += 1
print("files changed:", n)
