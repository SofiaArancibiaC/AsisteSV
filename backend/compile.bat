@echo off
echo.
echo === COMPILANDO MICROSERVICIOS ===
echo.
call cd C:\Github\AsisteSV\backend\ms-asiste-api
call mvn clean install -U
echo.
echo === COMPILACION COMPLETADA ===
pause
