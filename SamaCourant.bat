@echo off
chcp 65001 >nul
setlocal

set "PROJECT_DIR=%~dp0"
set "BIN_DIR=%PROJECT_DIR%bin"
set "MYSQL_JAR=%PROJECT_DIR%..\mysql-connector-java-8.0.30.jar"
set "JAVAFX_LIB=C:\Downloads\openjfx-21.0.13.1_windows-x64_bin-sdk\javafx-sdk-21.0.13.1\lib"

if not exist "%BIN_DIR%\samacourant\Main.class" (
    echo [ERREUR] Classes compilees introuvables : "%BIN_DIR%\samacourant\Main.class"
    pause
    exit /b 1
)

if not exist "%MYSQL_JAR%" (
    echo [ERREUR] Connecteur MySQL introuvable : "%MYSQL_JAR%"
    pause
    exit /b 1
)

if not exist "%JAVAFX_LIB%\javafx.controls.jar" (
    echo [ERREUR] Dossier JavaFX SDK introuvable : "%JAVAFX_LIB%"
    pause
    exit /b 1
)

echo Version de Java utilisee :
java -version
echo.
echo Lancement de SamaCourant...
java -Dfile.encoding=UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls -cp "%BIN_DIR%;%MYSQL_JAR%" samacourant.Main

if errorlevel 1 (
    echo.
    echo [ERREUR] Le lancement a echoue.
    pause
)
endlocal
