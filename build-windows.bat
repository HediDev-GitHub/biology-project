@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
    echo Java 17 ^(or newer^) was not found. Install a JDK from https://adoptium.net/ and run this file again.
    pause
    exit /b 1
)

if not exist "lib" mkdir "lib"
if not exist "lib\sqlite-jdbc-3.40.1.0.jar" (
    echo Downloading the embedded database driver...
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.40.1.0/sqlite-jdbc-3.40.1.0.jar' -OutFile 'lib\sqlite-jdbc-3.40.1.0.jar' -UseBasicParsing"
)
if not exist "lib\mysql-connector-j-8.4.0.jar" (
    echo Downloading the MySQL driver...
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar' -OutFile 'lib\mysql-connector-j-8.4.0.jar' -UseBasicParsing"
)

if exist "dist-build" rmdir /s /q "dist-build"
mkdir "dist-build\input"
if not exist "dist" mkdir "dist"

echo Compiling...
dir /s /b "src\*.java" > "dist-build\sources.txt"
javac -d "out" @"dist-build\sources.txt"
if errorlevel 1 goto fail

jar --create --file "dist-build\input\biolab-manager.jar" --main-class com.endlosoft.biolab.Main -C "out" .
copy /y "lib\sqlite-jdbc-3.40.1.0.jar" "dist-build\input\" >nul
copy /y "lib\mysql-connector-j-8.4.0.jar" "dist-build\input\" >nul

echo Creating the bundled Java runtime ^(no Java install needed for end users^)...
jlink --add-modules java.base,java.desktop,java.sql,java.prefs,java.logging,java.management,jdk.crypto.ec,jdk.unsupported --no-header-files --no-man-pages --strip-debug --output "dist-build\runtime"
if errorlevel 1 goto fail

echo Building the app bundle ^(dist\BioLabManager^)...
if exist "dist\BioLabManager" rmdir /s /q "dist\BioLabManager"
jpackage --type app-image --name BioLabManager --dest "dist" --input "dist-build\input" --main-jar biolab-manager.jar --main-class com.endlosoft.biolab.Main --runtime-image "dist-build\runtime" --vendor "BioLab Manager" --description "BioLab Manager - Laboratory Records"
if errorlevel 1 goto fail

echo Building the portable single-file jar ^(dist\BioLabManager.jar^)...
mkdir "dist-build\fat"
pushd "dist-build\fat"
jar xf "..\input\biolab-manager.jar"
jar xf "..\..\lib\sqlite-jdbc-3.40.1.0.jar"
jar xf "..\..\lib\mysql-connector-j-8.4.0.jar"
if not exist "META-INF\services" mkdir "META-INF\services"
echo com.mysql.cj.jdbc.Driver> "META-INF\services\java.sql.Driver"
echo org.sqlite.JDBC>> "META-INF\services\java.sql.Driver"
del /q "META-INF\*.SF" "META-INF\*.RSA" "META-INF\*.DSA" 2>nul
jar --create --file "..\..\dist\BioLabManager.jar" --main-class com.endlosoft.biolab.Main -C . .
popd
if errorlevel 1 goto fail

echo Zipping the Windows bundle...
powershell -NoProfile -Command "Compress-Archive -Path 'dist\BioLabManager' -DestinationPath 'dist\BioLabManager-Windows.zip' -Force"

echo.
echo Done! Give people dist\BioLabManager-Windows.zip - they extract it and double-click BioLabManager.exe. No Java or database setup needed.
pause
exit /b 0

:fail
echo.
echo Build failed - see the error above. Make sure a JDK 17 ^(not just a JRE^) is installed and on the PATH.
pause
exit /b 1
