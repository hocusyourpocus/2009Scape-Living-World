@echo off
setlocal DisableDelayedExpansion
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoLogo -NoProfile -STA -ExecutionPolicy Bypass -File "%~dp0Patch.ps1" -Action RestoreWorld
set "result=%ERRORLEVEL%"
echo.
pause
exit /b %result%
