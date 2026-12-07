#!/bin/bash
cd "$(dirname "$0")"
exec java -Dlfms.home="$PWD" -Dfile.encoding=UTF-8 -jar LFMS.jar
