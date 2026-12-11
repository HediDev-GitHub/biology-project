@echo off
setlocal
cd /d "%~dp0"

if exist "dist\BioLabManager\BioLabManager.exe" (
    start "" "dist\BioLabManager\BioLabManager.exe"
    exit /b 0
)

if exist "dist\BioLabManager.jar" (
    java -jar "dist\BioLabManager.jar"
    if errorlevel 1 (
        echo.
        echo BioLab Manager needs Java 17 or newer.
        echo Install it from https://adoptium.net/ or run build-windows.bat and use dist\BioLabManager\BioLabManager.exe instead - no Java needed for that one.
        pause
    )
    exit /b 0
)

echo Nothing to run yet. Please run build-windows.bat once to create the app ^(it needs a JDK 17^), then double-click this file again.
pause
