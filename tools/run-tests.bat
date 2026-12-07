@echo off
rem يشغّل الاختبارات الآلية على قاعدة SQLite مؤقتة (لا يمس بياناتك). يلزم JDK 8+ في PATH.
cd /d "%~dp0.."
if exist build_test rmdir /s /q build_test
mkdir build_test
dir /s /b src\*.java test\*.java > build_test\sources.txt
javac -encoding UTF-8 -source 8 -target 8 -cp "lib\sqlite-jdbc-3.36.0.3.jar" -d build_test @build_test\sources.txt
if errorlevel 1 goto :eof
java -Dfile.encoding=UTF-8 -Dlfms.home="%TEMP%\lfms-test-home" -cp "build_test;lib\sqlite-jdbc-3.36.0.3.jar" lfms.tests.AllTests
rmdir /s /q build_test
pause
