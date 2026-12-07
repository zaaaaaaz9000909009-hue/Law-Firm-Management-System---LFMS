#!/bin/bash
# يشغّل الاختبارات الآلية على قاعدة SQLite مؤقتة (لا يمس بياناتك). يلزم JDK 8+.
set -e
cd "$(dirname "$0")/.."
rm -rf build_test && mkdir -p build_test
javac -encoding UTF-8 -source 8 -target 8 -cp "lib/sqlite-jdbc-3.36.0.3.jar" -d build_test $(find src test -name "*.java")
java -Dfile.encoding=UTF-8 -Dlfms.home="$(mktemp -d)" -cp "build_test:lib/sqlite-jdbc-3.36.0.3.jar" lfms.tests.AllTests
rm -rf build_test
