@echo off
rem LFMS - تشغيل على ويندوز: انقر نقراً مزدوجاً على هذا الملف (يلزم Java 8 أو أحدث)
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Java is not installed. Please install Java 8 or newer from https://adoptium.net then run this file again.
  pause
  exit /b 1
)
start "" javaw -Dlfms.home="%~dp0." -Dfile.encoding=UTF-8 -jar LFMS.jar
