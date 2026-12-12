@echo off
rem Lance Fianatra a partir du fichier Fianatra.jar (Java 21 requis).
cd /d "%~dp0"
chcp 65001 >nul
if not exist Fianatra.jar (
    echo Fianatra.jar est introuvable : lancez d'abord creer_jar.bat
    pause
    exit /b 1
)
java -Dstdout.encoding=UTF-8 -jar Fianatra.jar
if errorlevel 1 (
    echo.
    echo Fianatra n'a pas pu demarrer. Verifiez Java 21 avec : java -version
)
pause
