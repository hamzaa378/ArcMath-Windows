@echo off
setlocal
set "APP_DIR=%~dp0"
set "ARCMATH_DATA=%APP_DIR%data-v4.26.18"
if not exist "%ARCMATH_DATA%" mkdir "%ARCMATH_DATA%"
set "APP_JAR=%APP_DIR%ArcMathStudio-Desktop-v4.26.18.jar"
if not exist "%APP_JAR%" (
  echo ERROR: ArcMath Studio v4.26.18 JAR is missing.
  pause
  exit /b 2
)
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" (
  "%JAVA_HOME%\bin\javaw.exe" "-Darcmath.userDataDir=%ARCMATH_DATA%" -jar "%APP_JAR%"
  exit /b %ERRORLEVEL%
)
where javaw.exe >nul 2>&1
if errorlevel 1 (
  echo ArcMath Studio requires Java 17 or newer. Install a full JDK or Java runtime.
  pause
  exit /b 3
)
javaw.exe "-Darcmath.userDataDir=%ARCMATH_DATA%" -jar "%APP_JAR%"
exit /b %ERRORLEVEL%
