@echo off
rem ============================================================
rem  نسخة احتياطية لقاعدة LFMS (وضع الشبكة) - شغّله على الجهاز الرئيسي
rem  عدّل مسار mysqldump إن لزم (يسأل عن كلمة المرور عند التشغيل؛ للجدولة التلقائية ضعها هنا بدل السؤال) ثم جدوله في "Task Scheduler" يومياً
rem ============================================================
set "MYSQLDUMP=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe"
set DBHOST=localhost
set DBUSER=lfms
set /p DBPASS=كلمة مرور مستخدم القاعدة lfms: 
set DBNAME=lfms_db
set OUTDIR=%~dp0..\backups

if not exist "%OUTDIR%" mkdir "%OUTDIR%"
for /f "tokens=1-3 delims=/- " %%a in ("%date%") do set D=%%a%%b%%c
set STAMP=%D%_%time:~0,2%%time:~3,2%
set STAMP=%STAMP: =0%

set MYSQL_PWD=%DBPASS%
"%MYSQLDUMP%" --host=%DBHOST% --user=%DBUSER% --default-character-set=utf8mb4 --single-transaction --hex-blob --result-file="%OUTDIR%\lfms_backup_%STAMP%.sql" %DBNAME%
if errorlevel 1 ( echo فشل النسخ الاحتياطي & pause & exit /b 1 )
echo تم: %OUTDIR%\lfms_backup_%STAMP%.sql
