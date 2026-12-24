@echo off
setlocal
set "APP_DIR=%~dp0"
set "ARCMATH_DATA=%APP_DIR%data-v4.26.22"
set "APP_JAR=%APP_DIR%ArcMathStudio-Desktop-v4.26.22.jar"
if not exist "%APP_JAR%" (
  echo ERROR: ArcMath Studio v4.26.22 JAR is missing.
  pause
  exit /b 2
)
set "JAVA_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE (
  where java.exe >nul 2>&1
  if errorlevel 1 (
    echo ArcMath Studio requires Java 17 or newer. Install a full JDK or Java runtime.
    pause
    exit /b 3
  )
  set "JAVA_EXE=java.exe"
)
if not exist "%ARCMATH_DATA%" mkdir "%ARCMATH_DATA%"
"%JAVA_EXE%" "-Darcmath.userDataDir=%ARCMATH_DATA%" -jar "%APP_JAR%" %*
set "RC=%ERRORLEVEL%"
if not "%RC%"=="0" (
  echo ArcMath Studio exited with code %RC%. Check the message above and Java version.
  pause
)
exit /b %RC%
