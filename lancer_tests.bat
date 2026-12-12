@echo off
rem Compile et lance tous les tests de Fianatra sur Windows (JDK 21 requis).
rem Résultat final : TOUS LES TESTS SONT REUSSIS, ou la liste de ce qui a échoué.
cd /d "%~dp0"
chcp 65001 >nul
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp "lib\*" -sourcepath src src\app\Main.java src\app\TestComplet.java src\app\TestInterface.java src\app\TestBaseDeDonnees.java
if errorlevel 1 (
    echo.
    echo Erreur de compilation : lisez le message ci-dessus.
    pause
    exit /b 1
)

set ECHECS=0

echo.
echo ===== 1/3 : Test complet (modele, services, quiz, donnees) =====
java -Dstdout.encoding=UTF-8 -cp "bin;lib\*" app.TestComplet
if errorlevel 1 set ECHECS=1

echo.
echo ===== 2/3 : Test de l'interface graphique =====
java -Dstdout.encoding=UTF-8 -cp "bin;lib\*" app.TestInterface
if errorlevel 1 set ECHECS=1

echo.
echo ===== 3/3 : Test de la base de donnees SQLite =====
java -Dstdout.encoding=UTF-8 -cp "bin;lib\*" app.TestBaseDeDonnees
if errorlevel 2 (
    echo Test de la base IGNORE : pilote SQLite absent du dossier lib.
) else (
    if errorlevel 1 set ECHECS=1
)

echo.
if "%ECHECS%"=="0" (
    echo ===== RESULTAT : TOUS LES TESTS SONT REUSSIS =====
) else (
    echo ===== RESULTAT : AU MOINS UN TEST A ECHOUE : lisez les lignes ECHEC ci-dessus =====
)
echo.
pause
