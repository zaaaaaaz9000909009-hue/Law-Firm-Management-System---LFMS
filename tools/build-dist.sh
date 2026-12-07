#!/bin/bash
# يبني مجلد dist جاهزاً للتشغيل على ويندوز وماك ولينكس من المصدر (يلزم JDK 8+)
set -e
cd "$(dirname "$0")/.."
rm -rf build_tmp dist && mkdir -p build_tmp dist/lib
javac -encoding UTF-8 -source 8 -target 8 -cp "lib/sqlite-jdbc-3.36.0.3.jar" -d build_tmp $(find src -name "*.java")
cp lib/sqlite-jdbc-3.36.0.3.jar dist/lib/
cp "lib/mysql-connector-java-5.1.49 (1).jar" dist/lib/mysql-connector-java-5.1.49.jar
printf 'Manifest-Version: 1.0\nMain-Class: lfms.Main\nClass-Path: lib/sqlite-jdbc-3.36.0.3.jar lib/mysql-connector-java-5.1.49.jar\n' > build_tmp/manifest.txt
jar cfm dist/LFMS.jar build_tmp/manifest.txt -C build_tmp .
cp tools/run-windows.bat tools/run-mac.command tools/run-linux.sh dist/
chmod +x dist/run-mac.command dist/run-linux.sh
rm -rf build_tmp
echo "تم: dist/LFMS.jar"
