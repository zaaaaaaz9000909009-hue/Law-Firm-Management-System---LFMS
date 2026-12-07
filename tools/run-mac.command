#!/bin/bash
# LFMS - تشغيل على ماك: انقر نقراً مزدوجاً (أول مرة: كليك يمين > Open). يلزم Java 8 أو أحدث.
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  osascript -e 'display dialog "Java is not installed. Install Java 8 or newer from https://adoptium.net and run this file again." buttons {"OK"} with icon caution'
  exit 1
fi
exec java -Dlfms.home="$PWD" -Dfile.encoding=UTF-8 -jar LFMS.jar
