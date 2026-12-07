-- =====================================================================
--  إعداد الجهاز الرئيسي (الخادم) لوضع الشبكة المحلية - نفّذه مرة واحدة (ويمكن إعادته بأمان)
--  الطريقة الأسهل على ويندوز: انقر نقراً مزدوجاً على tools\setup-mysql-server.bat فيسألك عن كلمة المرور.
--  يدوياً: استبدل __DB_PASSWORD__ بكلمة مرور تختارها (بدون ' أو \) ثم الصق المحتوى في MySQL Command Line Client.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS lfms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- مستخدم القاعدة: يُسمح له بالاتصال من أي جهاز في الشبكة ('%')
CREATE USER IF NOT EXISTS 'lfms'@'%' IDENTIFIED BY '__DB_PASSWORD__';
ALTER USER 'lfms'@'%' IDENTIFIED BY '__DB_PASSWORD__';
GRANT ALL PRIVILEGES ON lfms_db.* TO 'lfms'@'%';
FLUSH PRIVILEGES;

-- السماح بإرفاق مستندات كبيرة (مؤقت حتى إعادة تشغيل MySQL؛ للدوام ضع max_allowed_packet=64M تحت [mysqld] في my.ini)
SET GLOBAL max_allowed_packet = 67108864;

-- الجداول تُنشأ تلقائياً عند أول اتصال من البرنامج، ثم يطلب البرنامج إنشاء حساب المدير الأول
-- بكلمة مرور تختارها أنت (لا توجد حسابات أو كلمات مرور افتراضية).
