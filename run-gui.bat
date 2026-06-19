@echo off
setlocal
set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"
set "JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\jbr"

cd /d "%~dp0"

if not exist "%MVN%" (
    echo
    exit /b 1
)

"%MVN%" -q javafx:run
endlocal
