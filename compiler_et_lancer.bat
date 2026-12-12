@echo off
rem Compile et lance Fianatra sur Windows (Java 21 requis, JDK et pas seulement JRE).
cd /d "%~dp0"
chcp 65001 >nul
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp "lib\*" -sourcepath src src\app\Main.java
if errorlevel 1 (
    echo.
    echo Erreur de compilation : lisez le message ci-dessus.
    pause
    exit /b 1
)
copy /y src\ui\*.png bin\ui\ >nul
java -Dstdout.encoding=UTF-8 -cp "bin;lib\*" app.Main
echo.
pause
