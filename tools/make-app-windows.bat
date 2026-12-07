@echo off
rem ينتج تطبيق ويندوز مستقل (يتضمن Java فلا يحتاجها الجهاز الآخر). يلزم JDK 17+ على هذا الجهاز، وتنفيذ build-dist.bat أولاً.
rem النتيجة: installer\LFMS\LFMS.exe (مجلد يُنسخ كما هو). لإنتاج ملف تثبيت LFMS.exe/msi غيّر app-image إلى exe أو msi (يلزم WiX Toolset).
cd /d "%~dp0.."
jpackage --type app-image --name LFMS --input dist --main-jar LFMS.jar --main-class lfms.Main ^
  --add-modules java.desktop,java.sql,java.naming,java.management,java.logging,java.xml,java.prefs,java.security.sasl,jdk.unsupported ^
  --java-options "-Dfile.encoding=UTF-8" --dest installer
echo Done: installer\LFMS\LFMS.exe
