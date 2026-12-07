@echo off
rem يبني مجلد dist على ويندوز (يلزم JDK 8+ في PATH)
cd /d "%~dp0.."
if exist build_tmp rmdir /s /q build_tmp
if exist dist rmdir /s /q dist
mkdir build_tmp & mkdir dist\lib
dir /s /b src\*.java > build_tmp\sources.txt
javac -encoding UTF-8 -source 8 -target 8 -cp "lib\sqlite-jdbc-3.36.0.3.jar" -d build_tmp @build_tmp\sources.txt
if errorlevel 1 goto :eof
copy lib\sqlite-jdbc-3.36.0.3.jar dist\lib\ >nul
copy "lib\mysql-connector-java-5.1.49 (1).jar" dist\lib\mysql-connector-java-5.1.49.jar >nul
(echo Manifest-Version: 1.0& echo Main-Class: lfms.Main& echo Class-Path: lib/sqlite-jdbc-3.36.0.3.jar lib/mysql-connector-java-5.1.49.jar) > build_tmp\manifest.txt
jar cfm dist\LFMS.jar build_tmp\manifest.txt -C build_tmp .
copy tools\run-windows.bat dist\ >nul
rmdir /s /q build_tmp
echo Done: dist\LFMS.jar
