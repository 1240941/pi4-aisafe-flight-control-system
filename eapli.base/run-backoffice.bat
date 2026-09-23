@echo off
setlocal
cd /d "%~dp0"

set VER=1.4.0-SNAPSHOT
set MOD=aicontrol.app.backoffice.console
set JAR=%MOD%\target\%MOD%-%VER%.jar
set MAIN=eapli.aicontrol.app.backoffice.console.AiControlBackoffice

if not exist "%JAR%" (
    echo Missing %JAR%
    echo Build first:
    echo   mvn -B -pl aicontrol.app.backoffice.console -am package dependency:copy-dependencies -DskipTests
    exit /b 1
)

java -cp "%JAR%;%MOD%\target\dependency\*" %MAIN% %*
