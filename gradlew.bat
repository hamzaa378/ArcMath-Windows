@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run_gradle.ps1" %*
exit /b %errorlevel%
