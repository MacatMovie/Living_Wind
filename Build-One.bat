@echo off
setlocal EnableExtensions
rem Keep the console open when Windows/Explorer launches this through cmd /c.
rem CALL avoids the broken nested-quote behaviour that paths containing spaces can trigger.
if not defined LIVINGWIND_CMDK_RELAUNCH (
    echo %CMDCMDLINE% | findstr /I /C:" /c " >nul
    if not errorlevel 1 (
        set "LIVINGWIND_CMDK_RELAUNCH=1"
        cmd.exe /d /k call "%~f0" %*
        exit /b
    )
)
cd /d "%~dp0"

echo ============================================================
echo Living Wind - BUILD SELECTED
echo ============================================================
echo.
echo   A) Forge    1.20.1
echo   B) NeoForge 1.21.1
echo   C) Fabric   1.20.1
echo   D) Fabric   1.21.1
echo   E) Neoforge 26.1.x
echo   F) Fabric   26.1.x
echo   G) Neoforge 26.2.x
echo   H) Fabric   26.2.x
echo   I) Neoforge 26.3.x
echo   J) Fabric   26.3.x
echo   U) NeoForge 26.4.x
echo   V) Fabric   26.4.x
echo.
echo   K) NeoForge 1.21.1 - Client Edition
echo   L) Forge    1.20.1 - Client Edition
echo   M) Fabric   1.20.1 - Client Edition
echo   N) Fabric   1.21.1 - Client Edition
echo   O) NeoForge 26.1.x - Client Edition
echo   P) Fabric   26.1.x - Client Edition
echo   Q) NeoForge 26.2.x - Client Edition
echo   R) Fabric   26.2.x - Client Edition
echo   S) NeoForge 26.3.x - Client Edition
echo   T) Fabric   26.3.x - Client Edition
echo   W) NeoForge 26.4.x - Client Edition
echo   X) Fabric   26.4.x - Client Edition
echo.
echo Enter A-X, or combine letters to select multiple targets.
echo Example: A,C
echo.

if "%~1"=="" (
    set /p "SELECTION=Build target(s): "
    if not defined SELECTION (
        echo.
        echo No target entered. Nothing was built.
        echo.
        pause
        exit /b 1
    )
) else (
    set "SELECTION=%~1"
)

set "CLEANARG="
if /I "%~2"=="-Clean" set "CLEANARG=-Clean"

echo.
if defined CLEANARG (
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\build-selected.ps1" "%SELECTION%" -Clean
) else (
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\build-selected.ps1" "%SELECTION%"
)

set "EXITCODE=%ERRORLEVEL%"

echo.
echo ============================================================
if "%EXITCODE%"=="0" (
    echo BUILD SELECTED FINISHED SUCCESSFULLY.
    echo Output folder^(s^) listed above.
) else (
    echo BUILD SELECTED FAILED. Exit code: %EXITCODE%
    echo Check the logs folder for the failing target log.
)
echo ============================================================
echo.
pause
exit /b %EXITCODE%
