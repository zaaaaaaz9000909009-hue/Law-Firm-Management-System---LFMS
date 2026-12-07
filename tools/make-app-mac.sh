#!/bin/bash
# ينتج تطبيق ماك LFMS.app (ويمكن dmg) يتضمن Java. شغّله على جهاز ماك فيه JDK 17+ بعد ./tools/build-dist.sh
cd "$(dirname "$0")/.."
jpackage --type app-image --name LFMS --input dist --main-jar LFMS.jar --main-class lfms.Main \
  --add-modules java.desktop,java.sql,java.naming,java.management,java.logging,java.xml,java.prefs,java.security.sasl,jdk.unsupported \
  --java-options "-Dfile.encoding=UTF-8" --dest installer
# لملف dmg للتوزيع: غيّر app-image إلى dmg
echo "تم: installer/LFMS.app  (أول فتح: كليك يمين ثم Open لأن التطبيق غير موقّع)"
