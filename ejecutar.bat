@echo off
cd /d "%~dp0"
call compilar.bat
if errorlevel 1 exit /b 1
java -cp out ec.udla.triage.Main
