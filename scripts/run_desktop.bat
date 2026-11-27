@echo off
setlocal
cd /d "%~dp0.."
if not exist "desktop\dist\ArcMathStudio-Desktop-v4.26.18.jar" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "scripts\build_desktop.ps1" || exit /b 1
)
java -jar "desktop\dist\ArcMathStudio-Desktop-v4.26.18.jar" %*
