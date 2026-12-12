@echo off
rem Reconstruit Fianatra.jar apres une modification du code (JDK 21 requis).
cd /d "%~dp0"
chcp 65001 >nul
if exist build rmdir /s /q build
mkdir build
javac -encoding UTF-8 -d build -sourcepath src src\app\Main.java
if errorlevel 1 goto erreur
copy /y src\ui\*.png build\ui\ >nul
jar --create --file Fianatra.jar --manifest manifest.txt -C build .
if errorlevel 1 goto erreur
rmdir /s /q build
echo Fianatra.jar a ete cree.
pause
exit /b 0
:erreur
echo La creation du JAR a echoue : lisez le message ci-dessus.
pause
exit /b 1
