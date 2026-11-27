@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" (
  "%JAVA_HOME%\bin\java.exe" -jar "ArcMathStudio-Desktop-v4.26.18.jar" --self-test
) else (
  java.exe -jar "ArcMathStudio-Desktop-v4.26.18.jar" --self-test
)
if errorlevel 1 (echo FAILED & exit /b 1)
echo PASS: Portable Java 17 desktop self-test
