@echo off
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\resolve-26.4-neoforge.ps1" %*
set "RESULT=%ERRORLEVEL%"
pause
exit /b %RESULT%
