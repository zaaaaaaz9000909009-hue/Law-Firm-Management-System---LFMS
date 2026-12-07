@echo off
chcp 65001 >nul
rem يهيّئ قاعدة MySQL للمنظومة على هذا الجهاز (الجهاز الرئيسي): ينشئ lfms_db والمستخدم lfms بكلمة مرور تختارها.
set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL%" set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
if not exist "%MYSQL%" (
  echo لم أجد mysql.exe تلقائياً. اسحب الملف mysql.exe إلى هذه النافذة ثم اضغط Enter:
  set /p MYSQL=
)
echo.
echo اختر كلمة مرور لمستخدم قاعدة البيانات lfms (ستكتبها لاحقاً في إعدادات الاتصال على كل جهاز).
echo لا تستعمل الرموز: ' " \ %% ^^ ^& ^< ^> ^|
set /p LFMS_DBPASS=كلمة المرور: 
if "%LFMS_DBPASS%"=="" (echo لم تكتب كلمة مرور. & pause & exit /b 1)
powershell -NoProfile -Command "$t=[IO.File]::ReadAllText('%~dp0server_setup_mysql.sql',[Text.Encoding]::UTF8).Replace('__DB_PASSWORD__',$env:LFMS_DBPASS); [IO.File]::WriteAllText($env:TEMP+'\lfms_setup.sql',$t,(New-Object Text.UTF8Encoding $false))"
echo.
echo سيطلب الآن كلمة مرور root (التي وضعتها عند تثبيت MySQL). لن تظهر الأحرف أثناء الكتابة.
"%MYSQL%" -u root -p < "%TEMP%\lfms_setup.sql"
set RC=%ERRORLEVEL%
del "%TEMP%\lfms_setup.sql" >nul 2>nul
if not "%RC%"=="0" (echo. & echo فشل التنفيذ. تأكد من كلمة مرور root وأن خدمة MySQL تعمل.) else (echo. & echo تم بنجاح! شغّل البرنامج واكتب كلمة المرور نفسها في إعدادات الاتصال.)
pause
