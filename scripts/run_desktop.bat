@echo off
setlocal
cd /d "%~dp0.."
set /p VERSION=<VERSION
if not exist "desktop\dist\ArcMathStudio-Desktop-v%VERSION%.jar" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "scripts\build_desktop.ps1" || exit /b 1
)
java -jar "desktop\dist\ArcMathStudio-Desktop-v%VERSION%.jar" %*
